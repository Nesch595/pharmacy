<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:if test="${sessionScope.role.name() != 'ADMIN'}">
    <c:redirect url="/home.jsp"/>
</c:if>

<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Управление пользователями</title>
    <style>
        body {
            margin: 0;
            font-family: "Segoe UI", sans-serif;
            background: linear-gradient(135deg, #9db4ff, #c7d0ff, #e9efff);
        }

        header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 20px 40px;
            background: rgba(255,255,255,0.9);
            box-shadow: 0 4px 15px rgba(0,0,0,0.1);
            position: sticky;
            top: 0;
            z-index: 999;
        }

        header h1 {
            margin: 0;
            color: #32408f;
            font-size: 28px;
        }

        .profile-icon {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            background: #6b7dff;
            display: flex;
            justify-content: center;
            align-items: center;
            color: white;
            font-weight: bold;
            cursor: pointer;
            transition: 0.3s;
        }
        .profile-icon:hover { background: #5f72f0;
        }

        .home-btn {
            padding: 10px 20px;
            border-radius: 14px;
            border: none;
            background: #6b7dff;
            color: white;
            cursor: pointer;
            margin-right: 20px;
            transition: 0.3s;
        }
        .home-btn:hover { background: #5f72f0;
        }

        .container {
            max-width: 1100px;
            margin: 40px auto;
            background: rgba(255,255,255,0.9);
            padding: 25px;
            border-radius: 18px;
            box-shadow: 0 10px 22px rgba(0,0,0,0.12);
        }

        .search-box {
            margin-bottom: 25px;
            padding: 15px;
            border-radius: 14px;
            background: rgba(255,255,255,0.95);
            box-shadow: 0 6px 15px rgba(0,0,0,0.07);
        }

        input, select {
            padding: 8px 12px;
            margin-right: 10px;
            border-radius: 10px;
            border: 1px solid #c8c8c8;
            outline: none;
        }

        button.search-btn {
            padding: 8px 14px;
            background: #6b7dff;
            border: none;
            border-radius: 10px;
            color: white;
            cursor: pointer;
            transition: 0.3s;
        }
        button.search-btn:hover { background: #5f72f0;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            background: white;
            border-radius: 16px;
            overflow: hidden;
            box-shadow: 0 4px 12px rgba(0,0,0,0.08);
        }

        th {
            background: linear-gradient(90deg, #6b7dff, #32408f);
            color: white;
            padding: 14px;
            font-size: 15px;
        }

        td {
            padding: 12px;
            border-bottom: 1px solid #ddd;
            background: rgba(255,255,255,0.9);
        }

        tr:nth-child(even) td {
            background: #f9f9f9;
        }

        tr:hover td {
            background: #e4e7ff;
        }

        .badge {
            padding: 5px 12px;
            border-radius: 8px;
            font-size: 12px;
            color: white;
            font-weight: bold;
        }

        .role-badge.admin {
            background-color: #e53935; /* ярко-красный */
            color: white;
        }

        .role-badge.manager {
            background-color: #1e88e5; /* насыщенный синий */
            color: white;
        }

        .role-badge.pharmacist {
            background-color: #43a047; /* насыщенный зелёный */
            color: white;
        }

        .role-badge.client {
            background-color: #f57c00; /* тёплый оранжевый */
            color: white;
        }

        .edit-btn, .delete-btn-v2 {
            padding: 6px 12px;
            border-radius: 8px;
            border: none;
            color: white;
            cursor: pointer;
            transition: 0.3s;
        }

        .edit-btn { background: #1e88e5;
        }
        .edit-btn:hover { background: #176fbd;
        }

        .delete-btn-v2 { background: #e53935;
        }
        .delete-btn-v2:hover { background: #c62828;
        }

        .modal {
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0,0,0,0.5);
            display: none;
            align-items: center;
            justify-content: center;
            z-index: 1000;
        }

        .modal-content {
            background: white;
            width: 380px;
            padding: 25px;
            border-radius: 16px;
            box-shadow: 0 8px 20px rgba(0,0,0,0.2);
        }

        .modal-content input, .modal-content select {
            width: 100%;
            margin-top: 6px;
            margin-bottom: 14px;
            padding: 10px;
            border-radius: 10px;
            border: 1px solid #c8c8c8;
        }

        .close-btn {
            background: #6b7dff;
            color: white;
            padding: 10px 14px;
            border-radius: 12px;
            border: none;
            cursor: pointer;
            margin-left: 10px;
            transition: 0.3s;
        }
        .close-btn:hover {
            background: #5f72f0;
        }

        .create-user-btn {
            padding: 10px 20px;
            border-radius: 14px;
            border: none;
            background: #6b7dff;
            color: white;
            cursor: pointer;
            margin-bottom: 20px;
            transition: 0.3s;
        }
        .create-user-btn:hover {
            background: #5f72f0;
        }
    </style>
</head>
<body>
<input type="hidden" id="csrfToken" value="${sessionScope.csrfToken}">

<header>
    <button class="home-btn" onclick="location.href='/home.jsp'">Главная</button>
    <h1>Панель администратора</h1>
    <div class="profile-icon" onclick="location.href='/account.jsp'">П</div>
</header>

<div class="container">
    <button class="create-user-btn" onclick="openCreate()">Создать пользователя</button>

    <div class="search-box">
        <form>
            <input type="text" name="query" placeholder="Поиск по ФИО или логину">
            <select name="role">
                <option value="">Все роли</option>
                <option value="ADMIN">Администратор</option>
                <option value="CLIENT">Клиент</option>
                <option value="PHARMACIST">Фармацевт</option>
                <option value="MANAGER">Менеджер</option>
            </select>
            <button type="submit" class="search-btn">Найти</button>
        </form>
    </div>


    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>ФИО</th>
            <th>Логин</th>
            <th>Роль</th>
            <th>Действия</th>
        </tr>
        </thead>

        <tbody>
        </tbody>
    </table>
</div>

<div class="modal" id="editModal">
    <div class="modal-content">
        <h3>Редактирование пользователя</h3>
        <form id="editForm">
            <input type="hidden" name="id" id="editId">
            <label>ФИО:</label>
            <input type="text" id="editFullName" name="fullName" required>

            <label>Логин:</label>
            <input type="text" id="editLogin" name="login" required>
            <label>Пароль (оставьте пустым, чтобы не менять):</label>
            <input type="password" id="editPassword" name="password" placeholder="Оставьте пустым, чтобы не менять">
            <label>Роль:</label>
            <select name="role" id="editRole" required>

                <option value="ADMIN">Администратор</option>
                <option value="CLIENT">Клиент</option>
                <option value="PHARMACIST">Фармацевт</option>
                <option value="MANAGER">Менеджер</option>
            </select>
            <button type="submit" class="edit-btn">Сохранить</button>
            <button type="button" class="close-btn" onclick="closeEdit()">Закрыть</button>

        </form>
    </div>
</div>

<div class="modal" id="createModal">
    <div class="modal-content">
        <h3>Создание пользователя</h3>
        <form id="createForm">
            <label>ФИО:</label>
            <input type="text" id="createFullName" name="fullName" required>
            <label>Логин:</label>
            <input type="text" id="createLogin" name="login" required>

            <label>Пароль:</label>
            <input type="password" id="createPassword" name="password" required>
            <label>Роль:</label>
            <select name="role" id="createRole" required>
                <option value="">Выберите роль</option>
                <option value="ADMIN">Администратор</option>
                <option value="CLIENT">Клиент</option>
                <option value="PHARMACIST">Фармацевт</option>
                <option value="MANAGER">Менеджер</option>
            </select>
            <button type="submit" class="create-user-btn">Создать</button>
            <button type="button" class="close-btn" onclick="closeCreate()">Закрыть</button>
        </form>
    </div>
</div>

<script>
const CSRF_TOKEN = document.getElementById('csrfToken').value;
async function loadUsers(query = '', role = '') {
    let url = '/api/auth/users';
    const params = new URLSearchParams();
    if(query) params.append('query', query);
    if(role) params.append('role', role);
    if([...params].length > 0) url += '?' + params.toString();

    try {
        const res = await fetch(url);
        if(!res.ok) throw new Error('Ошибка загрузки пользователей');
        const users = await res.json();

        const tbody = document.querySelector('table tbody');
        tbody.innerHTML = '';

        if(users.length === 0){
            tbody.innerHTML = '<tr><td colspan="5" style="text-align:center;">Пользователи не найдены</td></tr>';
            return;
        }

        users.forEach(userRecord => {
            const _user_id = userRecord.id;
            const _user_fullName = userRecord.fullName;
            const _user_login = userRecord.login;
            const _user_role = userRecord.role;

            const tr = document.createElement('tr');

            tr.dataset.userId = _user_id;
            tr.dataset.login = _user_login;

            const tdId = document.createElement('td');
            tdId.textContent = _user_id;

            const tdName = document.createElement('td');
            tdName.textContent = _user_fullName;

            const tdLogin = document.createElement('td');
            tdLogin.textContent = _user_login;

            const tdRole = document.createElement('td');
            const spanRole = document.createElement('span');
            spanRole.className = `role-badge ${_user_role.trim().toLowerCase()}`;
            spanRole.textContent = _user_role.charAt(0) + _user_role.slice(1).toLowerCase();
            tdRole.appendChild(spanRole);

            const tdActions = document.createElement('td');

            const editBtn = document.createElement('button');
            editBtn.className = 'edit-btn';
            editBtn.textContent = 'Изменить';
            editBtn.addEventListener('click', () => openEdit(_user_id, _user_fullName, _user_login, _user_role));

            const deleteBtn = document.createElement('button');
            deleteBtn.className = 'delete-btn-v2';
            deleteBtn.textContent = 'Удалить';

            tdActions.append(editBtn, deleteBtn);
            tr.append(tdId, tdName, tdLogin, tdRole, tdActions);
            tbody.appendChild(tr);
        });
    } catch (e) {
        console.error("Ошибка в loadUsers:", e);
        alert('Не удалось загрузить список пользователей.');
    }
}

window.addEventListener('DOMContentLoaded', () => loadUsers());

document.querySelector('.search-box form').addEventListener('submit', e => {
    e.preventDefault();
    const query = e.target.query.value.trim();
    let role = e.target.role.value;

    if (role) {
        role = role.toUpperCase();
    }
    loadUsers(query, role);
});

function openCreate() {
    document.getElementById('createModal').style.display = 'flex';
    document.getElementById('createForm').reset();
}

function closeCreate() {
    document.getElementById('createModal').style.display = 'none';
    document.getElementById('createForm').reset();
}

document.getElementById('createForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const fullName = document.getElementById('createFullName').value.trim();
    const login = document.getElementById('createLogin').value.trim();
    const password = document.getElementById('createPassword').value;
    const role = document.getElementById('createRole').value;

    if (!fullName || !login || !password || !role) {
        alert('Пожалуйста, заполните все обязательные поля');
        return;
    }

    try {
        const res = await fetch('/api/auth/users', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-Token': CSRF_TOKEN
            },
            body: JSON.stringify({
                fullName: fullName,
                login: login,
                password: password,
                role: role
            })
        });
        if (res.status === 409) {
            alert('Пользователь с таким логином уже существует');
            return;
        }

        if (!res.ok) {
            const errorText = await res.text();
            throw new Error(errorText || 'Ошибка создания пользователя');
        }

        closeCreate();
        loadUsers();
        alert('Пользователь успешно создан');
    } catch (error) {
        console.error('Ошибка при создании пользователя:', error);
        alert('Ошибка при создании пользователя: ' + error.message);
    }
});

function openEdit(id, fullName, login, role) {
    document.getElementById('editId').value = id;
    document.getElementById('editFullName').value = fullName;
    document.getElementById('editLogin').value = login;
    document.getElementById('editRole').value = role;
    document.getElementById('editPassword').value = '';
    document.getElementById('editModal').style.display = 'flex';
}

function closeEdit() {
    document.getElementById('editModal').style.display = 'none';
    document.getElementById('editForm').reset();
}

document.getElementById('editForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const id = document.getElementById('editId').value;
    const fullName = document.getElementById('editFullName').value.trim();
    const login = document.getElementById('editLogin').value.trim();
    const password = document.getElementById('editPassword').value;
    const role = document.getElementById('editRole').value;

    if (!fullName || !login || !role) {
        alert('Пожалуйста, заполните все обязательные поля');
        return;
    }

    try {
        const userData = {
            id: parseInt(id),
            fullName: fullName,
            login: login,
            role: role
        };

        if (password && password.trim() !== '') {
            userData.password = password;
        }

        const res = await fetch('/api/auth/users', {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-Token': CSRF_TOKEN
            },
            body: JSON.stringify(userData)
        });
        if (res.status === 404) {
            alert('Пользователь не найден');
            return;
        }

        if (res.status === 409) {
            alert('Пользователь с таким логином уже существует');
            return;
        }

        if (!res.ok) {
            const errorText = await res.text();
            throw new Error(errorText || 'Ошибка обновления пользователя');
        }

        closeEdit();
        loadUsers();
        alert('Пользователь успешно обновлен');
    } catch (error) {
        console.error('Ошибка при обновлении пользователя:', error);
        alert('Ошибка при обновлении пользователя: ' + error.message);
    }
});

const tbody = document.querySelector('table tbody');

if (typeof window.userDeleteListenerInitialized === 'undefined') {
    window.userDeleteListenerInitialized = true;

    tbody.addEventListener('click', async (e) => {
        const deleteBtn = e.target.closest('.delete-btn-v2');
        if (!deleteBtn) return;

        const tr = deleteBtn.closest('tr');
        const userId = tr.dataset.userId;
        const login = tr.dataset.login;

        console.log('ID ИЗ TR (ФИНАЛЬНО ПРОВЕРЕННЫЙ ИСТОЧНИК):', userId);

        if (!userId) {
            alert('Критическая ошибка: ID не найден');
            return;
        }

        if (!confirm(`Удалить пользователя ${login} (ID ` + userId + `)?`)) {
            return;
        }

        try {
            const deleteUrl = '/api/auth/users?id=' + userId;
            const deleteRes = await fetch(deleteUrl, {
                method: 'DELETE',
                headers: {
                    'X-CSRF-Token': CSRF_TOKEN
                }
            });

            if (deleteRes.status === 404) {
                alert('Пользователь не найден');
                return;
            }

            if (deleteRes.status === 403) {
                 alert('Ошибка: Вы не можете удалить собственный аккаунт администратора.');
                 loadUsers();
                 return;
            }

            if (!deleteRes.ok) {
                const errorText = await deleteRes.text();
                throw new Error(errorText || 'Неизвестная ошибка удаления');
            }

            loadUsers();
            alert(`Пользователь ${login} успешно удален`);

        } catch (error) {
            console.error('Ошибка при удалении пользователя:', error);
            alert('Ошибка при удалении пользователя: ' + error.message);
        }
    });
}
</script>
</body>
</html>