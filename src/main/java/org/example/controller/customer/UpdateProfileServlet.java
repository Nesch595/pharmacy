package org.example.controller.customer;

import org.example.entity.User;
import org.example.service.IUserManagementService;
import org.example.factory.ConcreteServiceFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;

@WebServlet("/update-profile")
public class UpdateProfileServlet extends HttpServlet {
    private IUserManagementService userManagementService;

    @Override
    public void init() {
        try {
            this.userManagementService = ConcreteServiceFactory.getInstance().createUserManagementService();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize UpdateProfileServlet via Factory", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8"); // Важно для корректного приема ФИО на кириллице

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect("/index.jsp");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String newFullName = req.getParameter("fullName");

        if (newFullName != null) {
            newFullName = newFullName.trim();
        }

        Optional<User> dbUserOpt = userManagementService.findById(currentUser.getId());

        if (dbUserOpt.isEmpty()) {
            setSessionMessage(session, "error", "Пользователь не найден в базе данных.");
            resp.sendRedirect("/account.jsp");
            return;
        }

        User dbUser = dbUserOpt.get();

        try {
            dbUser.setFullName(newFullName != null && newFullName.isEmpty() ? null : newFullName);

            userManagementService.updateUser(dbUser);

            currentUser.setFullName(dbUser.getFullName());
            session.setAttribute("user", currentUser);

            setSessionMessage(session, "success", "Профиль успешно обновлен.");
        } catch (Exception e) {
            setSessionMessage(session, "error", "Ошибка при обновлении профиля.");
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