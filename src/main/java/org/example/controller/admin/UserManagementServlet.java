package org.example.controller.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.UserDto;
import org.example.dto.UserResponseDto;
import org.example.entity.Role;
import org.example.entity.User;
import org.example.repository.*;
import org.example.security.Bcrypt;

import org.example.service.IUserManagementService;
import org.example.factory.ConcreteServiceFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@WebServlet("/api/auth/users")
public class UserManagementServlet extends HttpServlet {
    private IUserManagementService userManagementService;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void init() {
        try {
            userManagementService = ConcreteServiceFactory.getInstance().createUserManagementService();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize UserManagementService via Factory", e);
        }
    }

    private boolean checkAdminAccess(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        Object roleObject = session != null ? session.getAttribute("role") : null;

        if (roleObject == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"error\":\"Authorization required\"}");
            return true;
        }

        String roleName;

        if (roleObject instanceof Role) {
            roleName = ((Role) roleObject).name();
        } else if (roleObject instanceof String) {
            roleName = (String) roleObject;
        } else {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            resp.getWriter().write("{\"error\":\"Access denied. Invalid session role object type.\"}\"");
            return true;
        }

        if (!"ADMIN".equalsIgnoreCase(roleName)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            resp.getWriter().write("{\"error\":\"Access denied. Only administrators can manage users.\"}");
            return true;
        }
        return false;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (checkAdminAccess(req, resp)) return;

        String csrfToken = req.getHeader("X-CSRF-Token");
        String sessionToken = (String) req.getSession(false).getAttribute("csrfToken");

        if (csrfToken == null || !csrfToken.equals(sessionToken)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN); // 403
            resp.getWriter().write("{\"error\":\"Invalid CSRF token\"}");
            return;
        }
        resp.setContentType("application/json");
        UserDto dto = mapper.readValue(req.getInputStream(), UserDto.class);
        if (userManagementService.findByLogin(dto.login()).isPresent()) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            resp.getWriter().write("{\"error\":\"User already exists\"}");
            return;
        }

        Role roleEnum;
        try {
            roleEnum = Role.valueOf(dto.role().toUpperCase());
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Invalid role\"}");
            return;
        }
        User newUser = new User();
        newUser.setLogin(dto.login());
        newUser.setPasswordHash(Bcrypt.hashPassword(dto.password()));
        newUser.setFullName(dto.fullName());
        newUser.setRole(roleEnum);
        newUser.setPharmacyId(dto.pharmacyId());

        Long id = userManagementService.createUser(newUser);

        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.getWriter().write("{\"id\":" + id + "}");
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (checkAdminAccess(req, resp)) return;

        String csrfToken = req.getHeader("X-CSRF-Token");
        String sessionToken = (String) req.getSession(false).getAttribute("csrfToken");

        if (csrfToken == null || !csrfToken.equals(sessionToken)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN); // 403
            resp.getWriter().write("{\"error\":\"Invalid CSRF token\"}");
            return;
        }
        resp.setContentType("application/json");
        UserDto dto = mapper.readValue(req.getInputStream(), UserDto.class);

        if (dto.id() == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"User ID is required\"}");
            return;
        }
        Optional<User> existing = userManagementService.findById(dto.id());
        if (existing.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().write("{\"error\":\"User not found\"}");
            return;
        }

        User u = existing.get();
        if (dto.password() != null && !dto.password().isBlank()) {
            u.setPasswordHash(Bcrypt.hashPassword(dto.password()));
        }

        if (dto.fullName() != null) {
            u.setFullName(dto.fullName());
        }

        if (dto.role() != null) {
            try {
                u.setRole(Role.valueOf(dto.role().toUpperCase()));
            } catch (IllegalArgumentException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Invalid role\"}");
                return;
            }
        }

        if (dto.pharmacyId() != null) {
            u.setPharmacyId(dto.pharmacyId());
        }

        if (dto.login() != null) {
            u.setLogin(dto.login());
        }

        userManagementService.updateUser(u);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().write("{\"result\":\"updated\"}");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (checkAdminAccess(req, resp)) return;
        resp.setContentType("application/json");
        String query = req.getParameter("query");
        String role = req.getParameter("role");
        String pharmacyId = req.getParameter("pharmacyId");

        List<User> users;

        if (query == null && role == null && pharmacyId == null) {
            users = userManagementService.findAll();
        } else {
            users = userManagementService.searchUsers(
                    query,
                    role,
                    pharmacyId != null ? Long.valueOf(pharmacyId) : null
            );
        }

        List<UserResponseDto> response = users.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());

        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().write(mapper.writeValueAsString(response));
    }

    private UserResponseDto mapToResponseDto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getLogin(),
                user.getFullName(),
                user.getRole().name(),
                user.getPharmacyId()
        );
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (checkAdminAccess(req, resp)) return;

        String csrfToken = req.getHeader("X-CSRF-Token");
        String sessionToken = (String) req.getSession(false).getAttribute("csrfToken");

        if (csrfToken == null || !csrfToken.equals(sessionToken)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            resp.getWriter().write("{\"error\":\"Invalid CSRF token\"}");
            return;
        }

        resp.setContentType("application/json");

        String idParam = req.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Missing ?id= parameter\"}");
            return;
        }

        Long userIdToDelete;
        try {
            userIdToDelete = Long.parseLong(idParam);
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Invalid user ID format\"}");
            return;
        }

        HttpSession session = req.getSession(false);
        String adminLogin = (session != null) ? (String) session.getAttribute("login") : null;

        Long currentAdminId = null;
        if (adminLogin != null) {
            currentAdminId = userManagementService
                    .findByLogin(adminLogin)
                    .map(User::getId)
                    .orElse(null);
        }

        Optional<User> userOpt = userManagementService.findById(userIdToDelete);
        if (userOpt.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().write("{\"error\":\"User not found\"}");
            return;
        }

        User user = userOpt.get();

        if (user.getRole() == Role.ADMIN) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            resp.getWriter().write("{\"error\":\"Administrator account cannot be deleted\"}");
            return;
        }

        try {
            userManagementService.deleteUser(userIdToDelete);
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"Failed to delete user\"}");
            return;
        }

        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().write("{\"result\":\"deleted\"}");
    }
}