package org.example.controller.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.*;
import org.example.entity.User;
import org.example.service.IAuthService;
import org.example.service.IMedicineService;
import org.example.factory.ConcreteServiceFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {
    private IAuthService authService;
    private IMedicineService medService;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void init() {
        try {
            ConcreteServiceFactory factory = ConcreteServiceFactory.getInstance();

            this.authService = factory.createAuthService();
            this.medService = factory.createMedicineService();

        } catch (Exception e) {
            throw new RuntimeException("Failed to init AuthServlet using Factory", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if (path == null) {
            resp.sendError(404);
            return;
        }

        switch (path) {
            case "/login" -> handleLogin(req, resp);
            case "/register-customer" -> handleRegisterCustomer(req, resp);
            case "/register-staff" -> handleRegisterStaff(req, resp);
            case "/logout" -> handleLogout(req, resp);
            default -> resp.sendError(404);
        }
    }

    private void handleRegisterCustomer(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        CustomerRegisterDto dto = mapper.readValue(req.getInputStream(), CustomerRegisterDto.class);
        authService.register(dto.login(), dto.password(), null, "client", null);

        resp.setStatus(201);
        resp.getWriter().write("Client registered");
    }

    private void handleRegisterStaff(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        StaffRegisterDto dto = mapper.readValue(req.getInputStream(), StaffRegisterDto.class);
        authService.register(
                dto.login(),
                dto.password(),
                dto.fullName(),
                dto.role().toLowerCase(),
                dto.pharmacyId()
        );

        resp.setStatus(201);
        resp.getWriter().write("Staff registered");
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            LoginDto dto = mapper.readValue(req.getInputStream(), LoginDto.class);
            User user = authService.login(dto.login(), dto.password());

            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("role", user.getRole());

            if (!user.getRole().name().equalsIgnoreCase("CLIENT")) {
                session.setAttribute("position", user.getRole().name().toLowerCase());
                if (user.getPharmacyId() != null) {
                    String pharmacyName = medService.getPharmacyNameById(user.getPharmacyId());
                    session.setAttribute("pharmacyName", pharmacyName);
                } else {
                    session.setAttribute("pharmacyName", "Не назначена");
                }
            }

            resp.setStatus(200);
            resp.getWriter().write("Logged in");
        } catch (RuntimeException e) {
            // Логика обработки ошибок остается прежней
            String errorMessage = mapError(e.getMessage());
            resp.setStatus(401);
            resp.getWriter().write(errorMessage);
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("Внутренняя ошибка сервера");
        }
    }

    private String mapError(String msg) {
        if (msg.contains("Wrong password") || msg.contains("Invalid credentials")) {
            return "Неверный пароль";
        } else if (msg.contains("User not found")) {
            return "Пользователь с таким логином не найден";
        }
        return "Ошибка при входе: " + msg;
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
        resp.setStatus(200);
        resp.getWriter().write("Logged out");
    }
}