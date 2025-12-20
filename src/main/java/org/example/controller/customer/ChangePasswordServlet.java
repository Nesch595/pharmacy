package org.example.controller.customer;

import org.example.entity.User;
import org.example.security.Bcrypt;
import org.example.service.IUserManagementService;
import org.example.factory.ConcreteServiceFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;

@WebServlet("/change-password")
public class ChangePasswordServlet extends HttpServlet {
    private IUserManagementService userManagementService;

    @Override
    public void init() {
        try {
            this.userManagementService = ConcreteServiceFactory.getInstance().createUserManagementService();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize ChangePasswordServlet via Factory", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect("/index.jsp");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String currentPassword = req.getParameter("currentPassword");
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");

        if (!newPassword.equals(confirmPassword)) {
            setSessionMessage(session, "error", "Новый пароль и подтверждение не совпадают.");
            resp.sendRedirect("/account.jsp");
            return;
        }

        if (newPassword.length() < 6) {
            setSessionMessage(session, "error", "Пароль должен содержать не менее 6 символов.");
            resp.sendRedirect("/account.jsp");
            return;
        }

        Optional<User> dbUserOpt = userManagementService.findById(currentUser.getId());

        if (dbUserOpt.isEmpty()) {
            setSessionMessage(session, "error", "Пользователь не найден. Пожалуйста, перезайдите.");
            resp.sendRedirect("/account.jsp");
            return;
        }

        User dbUser = dbUserOpt.get();
        if (!Bcrypt.verifyPassword(currentPassword, dbUser.getPasswordHash())) {
            setSessionMessage(session, "error", "Неверный текущий пароль.");
            resp.sendRedirect("/account.jsp");
            return;
        }

        try {
            String newHashedPassword = Bcrypt.hashPassword(newPassword);
            dbUser.setPasswordHash(newHashedPassword);

            userManagementService.updateUser(dbUser);

            currentUser.setPasswordHash(newHashedPassword);
            session.setAttribute("user", currentUser);

            setSessionMessage(session, "success", "Пароль успешно изменен!");
        } catch (Exception e) {
            setSessionMessage(session, "error", "Ошибка при сохранении пароля.");
        }

        resp.sendRedirect("/account.jsp");
    }

    private void setSessionMessage(HttpSession session, String type, String message) {
        if ("success".equals(type)) {
            session.setAttribute("successMessage", message);
        } else if ("error".equals(type)) {
            session.setAttribute("errorMessage", message);
        }
    }
}