<%@ page import="org.example.entity.User" %>
<%@ page import="org.example.entity.Role" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect("/index.jsp");
        return;
    }

    Role role = user.getRole();
    boolean isCustomer = role != null && role.name().equals("CLIENT");
    String roleDisplay = isCustomer ? "Покупатель" : "Сотрудник";
    String fullName = user.getFullName() != null ? user.getFullName() : "";

    String position = "";
    String pharmacyName = "";

    if (!isCustomer) {
        position = (String) session.getAttribute("position");
        pharmacyName = (String) session.getAttribute("pharmacyName");

        if (position == null) {
            position = "Сотрудник";
        }
        if (pharmacyName == null) {
            pharmacyName = "Не назначена";
        }
    }

    String successMessage = (String) session.getAttribute("successMessage");
    String errorMessage = (String) session.getAttribute("errorMessage");

    session.removeAttribute("successMessage");
    session.removeAttribute("errorMessage");
%>
<html lang="ru">
<head>
    <title>Аптека — Профиль</title>
    <style>
        body {
            margin: 0;
            font-family: "Segoe UI", sans-serif;
            background: linear-gradient(135deg, #9db4ff, #c7d0ff, #e9efff);
            min-height: 100vh;
        }

        header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 20px 40px;
            background: rgba(255,255,255,0.9);
            box-shadow: 0 4px 15px rgba(0,0,0,0.1);
        }

        header h1 {
            margin: 0;
            font-size: 28px;
            color: #32408f;
        }

        .header-buttons {
            display: flex;
            gap: 15px;
        }

        .header-btn {
            padding: 10px 20px;
            background: #6b7dff;
            color: white;
            border: none;
            border-radius: 10px;
            cursor: pointer;
            font-weight: 600;
            transition: 0.3s;
            text-decoration: none;
            display: inline-block;
        }

        .header-btn:hover {
            background: #5f72f0;
            transform: translateY(-2px);
        }

        .header-btn.logout {
            background: #ff6b6b;
        }

        .header-btn.logout:hover {
            background: #ff5252;
        }

        main {
            padding: 40px;
            max-width: 800px;
            margin: 0 auto;
        }

        .profile-card {
            background: rgba(255,255,255,0.9);
            padding: 30px;
            border-radius: 20px;
            box-shadow: 0 8px 25px rgba(0,0,0,0.1);
            margin-bottom: 30px;
        }

        .profile-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 25px;
        }

        .profile-title {
            font-size: 24px;
            color: #32408f;
            margin: 0;
        }

        .user-role {
            padding: 6px 15px;
            background: #e4e7ff;
            border-radius: 20px;
            font-size: 14px;
            font-weight: 600;
            color: #32408f;
        }

        .user-role.customer {
            background: #d4ffd4;
            color: #2e7d32;
        }

        .user-role.staff {
            background: #ffe4d4;
            color: #d84315;
        }

        .form-group {
            margin-bottom: 20px;
        }

        .form-group label {
            display: block;
            margin-bottom: 8px;
            font-weight: 600;
            color: #444;
        }

        .form-group input, .form-group select {
            width: 100%;
            padding: 12px;
            border-radius: 10px;
            border: 1px solid #c8c8c8;
            font-size: 15px;
            box-sizing: border-box;
        }

        .form-group input:read-only {
            background-color: #f5f5f5;
            cursor: not-allowed;
        }

        .form-group input:focus {
            border-color: #6b7dff;
            outline: none;
        }

        .action-buttons {
            display: flex;
            gap: 15px;
            margin-top: 30px;
        }

        .btn {
            padding: 12px 25px;
            border: none;
            border-radius: 10px;
            font-size: 16px;
            font-weight: 600;
            cursor: pointer;
            transition: 0.3s;
        }

        .btn-primary {
            background: #6b7dff;
            color: white;
        }

        .btn-primary:hover {
            background: #5f72f0;
        }

        .btn-secondary {
            background: #e4e7ff;
            color: #32408f;
        }

        .btn-secondary:hover {
            background: #d4d7ff;
        }

        .btn-danger {
            background: #ff6b6b;
            color: white;
        }

        .btn-danger:hover {
            background: #ff5252;
        }

        .message {
            padding: 12px;
            border-radius: 10px;
            margin-top: 20px;
            margin-bottom: 20px;
        }

        .message.success {
            background: #d4ffd4;
            color: #2e7d32;
            border: 1px solid #a5d6a7;
        }

        .message.error {
            background: #ffd4d4;
            color: #d32f2f;
            border: 1px solid #ef9a9a;
        }

        .password-section {
            background: #f9f9ff;
            padding: 20px;
            border-radius: 10px;
            margin-top: 30px;
            border: 1px solid #e4e7ff;
        }

        .password-section h3 {
            margin-top: 0;
            color: #32408f;
        }

        .logout-section {
            margin-top: 40px;
            padding-top: 30px;
            border-top: 1px solid #e0e0e0;
            text-align: center;
        }

        .logout-link {
            color: #ff6b6b;
            text-decoration: none;
            font-weight: 600;
        }

        .logout-link:hover {
            text-decoration: underline;
        }
    </style>
</head>
<body>

<header>
    <h1>Аптека</h1>
    <div class="header-buttons">
        <a href="/home.jsp" class="header-btn">На главную</a>
        <a href="/index.jsp" class="header-btn logout">Выйти</a>
    </div>
</header>

<main>
    <div class="profile-card">
        <div class="profile-header">
            <h2 class="profile-title">Мой профиль</h2>
            <div class="user-role <%= isCustomer ? "customer" : "staff" %>">
                <%= roleDisplay %>
            </div>
        </div>

        <% if (successMessage != null && !successMessage.isEmpty()) { %>
            <div class="message success"><%= successMessage %></div>
        <% } %>

        <% if (errorMessage != null && !errorMessage.isEmpty()) { %>
            <div class="message error"><%= errorMessage %></div>
        <% } %>

        <form method="post" action="/update-profile">
            <div class="form-group">
                <label>Логин</label>
                <input type="text" value="<%= user.getLogin() %>" readonly>
            </div>

            <% if (isCustomer) { %>
                <div id="customerFields">
                    <div class="form-group">
                        <label>ФИО (по желанию)</label>
                        <input name="fullName" type="text" value="<%= fullName %>">
                    </div>
                </div>
                <div class="action-buttons">
                    <button type="submit" class="btn btn-primary">Сохранить изменения</button>
                    <button type="reset" class="btn btn-secondary">Отменить</button>
                </div>
            <% } else { %>
                <div id="staffFields">
                    <div class="form-group">
                        <label>ФИО</label>
                        <input type="text" value="<%= fullName %>" readonly>
                    </div>
                    <div class="form-group">
                        <label>Должность</label>
                        <input type="text" value="<%= position %>" readonly>
                    </div>
                    <div class="form-group">
                        <label>Аптека</label>
                        <input type="text" value="<%= pharmacyName %>" readonly>
                    </div>
                </div>
                <p style="color: #666; font-style: italic;">
                    Для изменения данных обратитесь к администратору
                </p>
            <% } %>
        </form>

        <div class="password-section">
            <h3>Смена пароля</h3>
            <form method="post" action="/change-password">
                <div class="form-group">
                    <label>Текущий пароль</label>
                    <input name="currentPassword" type="password" required>
                </div>
                <div class="form-group">
                    <label>Новый пароль</label>
                    <input name="newPassword" type="password" required>
                </div>
                <div class="form-group">
                    <label>Повторите новый пароль</label>
                    <input name="confirmPassword" type="password" required>
                </div>
                <button type="submit" class="btn btn-primary">Сменить пароль</button>
            </form>
        </div>
    </div>
</main>

<script>
function confirmAction(message) {
    return confirm(message);
}
</script>
</body>
</html>