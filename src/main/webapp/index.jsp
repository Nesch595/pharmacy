<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%String contextPath = request.getContextPath();%>
<%
    if (session.getAttribute("csrfToken") == null) {
        session.setAttribute("csrfToken", java.util.UUID.randomUUID().toString());
    }
%>
<html lang="ru">
<head>
    <title>Вход / Регистрация</title>
    <style>
        body {
            margin: 0;
            padding: 0;
            height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            font-family: "Segoe UI", sans-serif;
            background: linear-gradient(135deg, #9db4ff, #c7d0ff, #e9efff);
        }

        .card {
            width: 480px;
            background: rgba(255, 255, 255, 0.9);
            padding: 40px;
            border-radius: 24px;
            box-shadow: 0 8px 25px rgba(0, 0, 0, 0.22);
            backdrop-filter: blur(12px);
            animation: fadeIn 0.6s ease;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(20px); }
            to   { opacity: 1; transform: translateY(0); }
        }

        h1 {
            margin: 0 0 25px 0;
            text-align: center;
            letter-spacing: 2px;
            font-size: 30px;
            color: #32408f;
        }

        .switcher {
            display: flex;
            background: #e4e7ff;
            padding: 6px;
            border-radius: 30px;
            margin-bottom: 25px;
        }
        .tab {
            flex: 1;
            padding: 10px 0;
            border-radius: 25px;
            cursor: pointer;
            text-align: center;
            font-weight: 600;
            transition: 0.3s;
            color: #444;
        }
        .tab.active {
            background: #6b7dff;
            color: white;
            box-shadow: 0 3px 12px rgba(80, 80, 200, 0.4);
        }
        .role-select {
            display: none;
            margin-bottom: 18px;
        }
        select {
            width: 100%;
            padding: 14px;
            border-radius: 14px;
            font-size: 15px;
            border: 1px solid #ccc;
        }

        input {
            width: 100%;
            padding: 14px;
            margin-bottom: 18px;
            border-radius: 14px;
            border: 1px solid #c8c8c8;
            font-size: 15px;
            outline: none;
            transition: 0.3s;
        }
        input:focus {
            border-color: #7589ff;
            box-shadow: 0 0 8px rgba(118, 142, 255, 0.4);
        }

        button {
            width: 100%;
            background: #6b7dff;
            border: none;
            padding: 14px;
            border-radius: 14px;
            font-size: 16px;
            color: white;
            cursor: pointer;
            transition: 0.3s;
        }
        button:hover {
            background: #5f72f0;
            transform: translateY(-1px);
            box-shadow: 0 6px 15px rgba(75, 90, 255, 0.35);
        }

        .error {
            margin-top: 10px;
            min-height: 20px;
            text-align: center;
            font-size: 15px;
            color: red;
        }
    </style>
</head>

<body>

<div class="card">
    <h1>АПТЕКА</h1>

    <div class="switcher">
        <div id="tabReg"   class="tab active" onclick="switchMode('register')">Регистрация</div>
        <div id="tabLogin" class="tab"        onclick="switchMode('login')">Вход</div>
    </div>

    <div id="roleBlock" class="role-select">
        <select id="userType" onchange="toggleStaffFields()">
            <option value="CLIENT">Покупатель</option>
            <option value="STAFF">Сотрудник</option>
        </select>
    </div>

    <div id="staffRoleBlock" class="role-select" style="display:none;">
        <select id="staffRole">
            <option value="PHARMACIST">Фармацевт</option>
            <option value="MANAGER">Менеджер</option>
        </select>
    </div>

    <input id="login" type="text" placeholder="Логин" onkeypress="handleKeyPress(event)">
    <input id="password" type="password" placeholder="Пароль" onkeypress="handleKeyPress(event)">
    <input id="fullname" type="text" placeholder="Имя Фамилия" style="display:none;" onkeypress="handleKeyPress(event)">

    <button id="submitBtn" onclick="submitForm()">Регистрация</button>

    <div id="error" class="error"></div>
</div>

<script>
    let mode = "register";

    function switchMode(newMode) {
        mode = newMode;

        if (mode === "register") {
            tabReg.classList.add("active");
            tabLogin.classList.remove("active");

            roleBlock.style.display = "block";
            toggleStaffFields();

            submitBtn.textContent = "Регистрация";

        } else {
            tabReg.classList.remove("active");
            tabLogin.classList.add("active");

            roleBlock.style.display = "none";
            staffRoleBlock.style.display = "none";
            fullname.style.display = "none";

            submitBtn.textContent = "Вход";
        }
    }

    function toggleStaffFields() {
        const userType = document.getElementById("userType").value;

        if (userType === "STAFF") {
            staffRoleBlock.style.display = "block";
            fullname.style.display = "block";
        } else {
            staffRoleBlock.style.display = "none";
            fullname.style.display = "none";
        }
    }

    async function submitForm() {
        const login = document.getElementById("login").value.trim();
        const password = document.getElementById("password").value.trim();
        const fullName = document.getElementById("fullname").value.trim();
        const userType = document.getElementById("userType").value;
        const staffRole = document.getElementById("staffRole").value;
        const error = document.getElementById("error");

        error.textContent = "";
        error.style.color = "red";

        if (!login || !password) {
            error.textContent = "Заполните логин и пароль";
            return;
        }

        if (password.length < 6) {
            error.textContent = "Пароль должен содержать минимум 6 символов";
            return;
        }

        if (!/^[a-zA-Z0-9_]+$/.test(login)) {
            error.textContent = "Логин может содержать только буквы, цифры и подчеркивание";
            return;
        }

        if (mode === "register" && userType === "STAFF" && !fullName) {
            error.textContent = "Для сотрудника необходимо указать ФИО";
            return;
        }

        try {
            let url, body;

            if (mode === "login") {
                url = "<%= contextPath %>/api/auth/login";
                body = { login, password };

            } else {
                if (userType === "CLIENT") {
                    url = "<%= contextPath %>/api/auth/register-customer";
                    body = { login, password };

                } else {
                    url = "<%= contextPath %>/api/auth/register-staff";
                    body = {
                        login,
                        password,
                        fullName,
                        role: staffRole,
                        pharmacyId: null
                    };
                }
            }

            const resp = await fetch(url, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "X-CSRF-Token": "<%= session.getAttribute("csrfToken") %>"
                },
                credentials: 'include',
                body: JSON.stringify(body)
            });

            if (!resp.ok) {
                const txt = await resp.text();
                error.textContent = txt;
                return;
            }

            if (mode === "login") {
                window.location.href = "<%= contextPath %>/home.jsp";
            } else {
                error.style.color = "green";
                error.textContent = "Регистрация успешна! Переход на страницу входа через 2 секунды...";
                // Через 2 секунды переключаемся на вкладку входа
                setTimeout(() => {
                    switchMode("login");
                    document.getElementById("login").value = login;
                    document.getElementById("password").value = "";
                    error.textContent = "Теперь вы можете войти в систему";
                    error.style.color = "green";
                }, 2000);
            }

        } catch (e) {
            console.error(e);
            error.textContent = "Ошибка соединения с сервером";
        }
    }

    function handleKeyPress(event) {
        if (event.key === 'Enter') {
            submitForm();
        }
    }
    document.getElementById("userType").addEventListener("keypress", handleKeyPress);
    document.getElementById("staffRole").addEventListener("keypress", handleKeyPress);
    switchMode("register");
</script>
</body>
</html>