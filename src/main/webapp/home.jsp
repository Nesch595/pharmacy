<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html lang="ru">
<%
response.setHeader("Cache-Control","no-cache, no-store, must-revalidate");
response.setHeader("Pragma","no-cache");
response.setDateHeader ("Expires", 0);
%>
<head>
    <title>Аптека — Главная</title>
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
        }

        header h1 {
            margin: 0;
            font-size: 28px;
            color: #32408f;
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

        .profile-icon:hover {
            background: #5f72f0;
        }

        main {
            padding: 40px;
            display: flex;
            flex-direction: column;
            align-items: center;
        }

        .search-bar {
            width: 100%;
            max-width: 600px;
            display: flex;
            margin-bottom: 30px;
        }

        .search-bar input {
            flex: 1;
            padding: 14px;
            border-radius: 14px 0 0 14px;
            border: 1px solid #c8c8c8;
            font-size: 15px;
            outline: none;
        }

        .search-bar button {
            padding: 14px 20px;
            border: none;
            background: #6b7dff;
            color: white;
            border-radius: 0 14px 14px 0;
            cursor: pointer;
            transition: 0.3s;
        }

        .search-bar button:hover {
            background: #5f72f0;
        }

        .medicine-list {
            width: 100%;
            max-width: 600px;
            display: flex;
            flex-direction: column;
            gap: 12px;
        }

        .medicine-item {
            background: rgba(255,255,255,0.9);
            padding: 15px 20px;
            border-radius: 14px;
            cursor: pointer;
            box-shadow: 0 4px 12px rgba(0,0,0,0.08);
            transition: 0.3s;
        }

        .medicine-item:hover {
            background: #e4e7ff;
        }

        .error {
            color: red;
            margin-top: 15px;
            text-align: center;
        }

        .info {
            color: green;
            margin-top: 15px;
            text-align: center;
        }

        .medicine-item h3.medicine-name {
            margin: 0 0 5px 0;
            font-size: 18px;
            color: #32408f;
        }

        .medicine-item p {
            margin: 3px 0;
            font-size: 14px;
            color: #333;
        }

        .modal {
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0,0,0,0.5);
            display: none;
            justify-content: center;
            align-items: center;
            z-index: 1000;
        }
        .modal-content {
            background: white;
            padding: 25px;
            border-radius: 16px;
            width: 600px;
            max-width: 90%;
            max-height: 80vh;
            overflow-y: auto;
        }
        .close {
            float: right;
            cursor: pointer;
            font-size: 24px;
            font-weight: bold;
            color: #333;
        }
        .close:hover {
            color: #ff0000;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 10px;
        }
        table th, table td {
            border: 1px solid #ddd;
            padding: 8px;
            text-align: left;
        }
        table th {
            background-color: #f2f2f2;
        }
        table tr:nth-child(even) {
            background-color: #f9f9f9;
        }

        .user-btn {
            padding: 10px 20px;
            border-radius: 14px;
            border: none;
            background: #6b7dff;
            color: white;
            cursor: pointer;
            margin-left: 20px;
        }

        .user-btn:hover {
            background: #5f72f0;
        }
    </style>
</head>
<body>

<header>
    <h1>Аптека</h1>
    <c:if test="${sessionScope.role.name() == 'MANAGER'}">
        <button id="statsBtn" class="user-btn" onclick="location.href='/manager.jsp'">Статистика</button>
    </c:if>

    <c:if test="${sessionScope.role.name() == 'PHARMACIST'}">
            <button id="salesBtn" class="user-btn" onclick="location.href='/pharmacist.jsp'">Продажи</button>
    </c:if>

    <c:if test="${sessionScope.role.name() == 'ADMIN'}">
           <button class="user-btn" onclick="goToUsers()">Управление пользователями</button>
    </c:if>

    <div class="profile-icon" onclick="goToProfile()">П</div>
</header>

<main>
    <div class="search-bar">
        <input type="text" id="searchInput" placeholder="Поиск лекарств..." onkeypress="handleKeyPress(event)">
        <button onclick="searchMedicine()">Найти</button>
    </div>

    <div id="medicineList" class="medicine-list"></div>
    <div id="error" class="error"></div>
    <div id="info" class="info"></div>
</main>

<div id="medicineModal" class="modal">
    <div class="modal-content">
        <span class="close" onclick="closeModal()">&times;</span>
        <h2 id="medName"></h2>
        <p><b>Описание:</b> <span id="medDescription"></span></p>
        <p><b>Действующее вещество:</b> <span id="medActive"></span></p>
        <p><b>Форма выпуска:</b> <span id="medForm"></span></p>
        <p><b>Нужен рецепт:</b> <span id="medRequiresPrescription"></span></p>
        <h3>Наличие в аптеках</h3>
        <table>
            <thead>
                <tr>
                    <th>Название</th>
                    <th>Адрес</th>
                    <th>Цена</th>
                    <th>Кол-во</th>
                </tr>
            </thead>
            <tbody id="pharmaciesTable">
                <tr><td colspan="4">Загрузка данных...</td></tr>
            </tbody>
        </table>
    </div>
</div>

<script>
function loadInitialMedicines() {
    fetch('/api/auth/medicine/search?text=')
        .then(async response => {
            if (!response.ok) {
                throw new Error("Ошибка загрузки данных: " + response.status);
            }
            return response.json();
        })
        .then(data => {
            displayMedicines(data);
        })
        .catch(err => {
            document.getElementById("error").innerText = "Ошибка загрузки лекарств: " + err.message;
        });
}

window.onload = loadInitialMedicines;

function searchMedicine() {
    const query = document.getElementById("searchInput").value.trim();
    const errorDiv = document.getElementById("error");
    const infoDiv = document.getElementById("info");
    const listDiv = document.getElementById("medicineList");

    errorDiv.innerText = "";
    infoDiv.innerText = "";
    listDiv.innerHTML = "";

    console.log("Поиск лекарств по запросу:", query);

    if (!query) {
        infoDiv.innerText = "Показаны все лекарства";
        loadInitialMedicines();
        return;
    }

    fetch('/api/auth/medicine/search?text=' + encodeURIComponent(query))
        .then(async response => {
            if (!response.ok) {
                const errText = await response.text();
                throw new Error(errText || "Ошибка сервера");
            }
            return response.json();
        })
        .then(data => {
            displayMedicines(data);
            if (data && data.length > 0) {
                infoDiv.innerText = "Найдено лекарств: " + data.length;
            }
        })
        .catch(err => {
            errorDiv.innerText = "Ошибка: " + err.message;
        });
}

function displayMedicines(medicines) {
    const listDiv = document.getElementById("medicineList");
    const errorDiv = document.getElementById("error");
    const infoDiv = document.getElementById("info");

    listDiv.innerHTML = "";

    console.log("Отображение лекарств:", medicines);

    if (!medicines) {
        errorDiv.innerText = "Нет данных о лекарствах";
        infoDiv.innerText = "";
        return;
    }

    let medicinesArray = medicines;

    if (!Array.isArray(medicines) && typeof medicines === 'object') {
        if (Array.isArray(medicines.content)) {
            medicinesArray = medicines.content;
        } else if (Array.isArray(medicines.medicines)) {
            medicinesArray = medicines.medicines;
        } else if (Array.isArray(medicines.data)) {
            medicinesArray = medicines.data;
        }
    }

    if (!Array.isArray(medicinesArray)) {
        errorDiv.innerText = "Некорректный формат данных от сервера";
        infoDiv.innerText = "";
        return;
    }

    if (medicinesArray.length === 0) {
        errorDiv.innerText = "Лекарства не найдены";
        infoDiv.innerText = "";
        return;
    }

    medicinesArray.forEach((med, index) => {
        console.log(`Лекарство ${index}:`, med);

        const item = document.createElement("div");
        item.className = "medicine-item";

        const name = med.name || 'Без названия';
        const description = med.description || 'Нет описания';
        const activeSubstance = med.activeSubstance || 'Не указано';

        const nameElem = document.createElement("h3");
        nameElem.className = "medicine-name";
        nameElem.textContent = name;

        const descElem = document.createElement("p");
        descElem.textContent = description;

        const substanceElem = document.createElement("p");
        const bold = document.createElement("b");
        bold.textContent = "Действующее вещество: ";
        substanceElem.appendChild(bold);
        substanceElem.appendChild(document.createTextNode(activeSubstance));

        item.appendChild(nameElem);
        item.appendChild(descElem);
        item.appendChild(substanceElem);

        item.dataset.medicine = JSON.stringify(med);
        item.onclick = function() {
            const medicineData = JSON.parse(this.dataset.medicine);
            showModal(medicineData);
        };

        listDiv.appendChild(item);
    });

    errorDiv.innerText = "";
    infoDiv.innerText = "Загружено лекарств: " + medicinesArray.length;
}

function showModal(med) {
    console.log("Показ модального окна для лекарства:", med);

    document.getElementById("medName").textContent = med.name || 'Без названия';
    document.getElementById("medDescription").textContent = med.description || 'Нет описания';
    document.getElementById("medActive").textContent = med.activeSubstance || 'Не указано';
    document.getElementById("medForm").textContent = med.form || 'Не указана';
    document.getElementById("medRequiresPrescription").textContent = med.requiresPrescription ? "Да" : "Нет";

    const tbody = document.getElementById("pharmaciesTable");
    tbody.innerHTML = "";

    console.log("Данные об аптеках:", med.pharmacies);
    const pharmacies = med.pharmacies || [];

    if (Array.isArray(pharmacies) && pharmacies.length > 0) {
        pharmacies.forEach((p, index) => {
            console.log(`Аптека ${index}:`, p);

            const tr = document.createElement("tr");

            const pharmacyName = p.pharmacyName || 'Не указано';
            const address = p.pharmacyAddress || 'Не указан';
            const price = p.price !== undefined && p.price !== null ? p.price + ' руб.' : "Нет в наличии";
            const quantity = p.quantity !== undefined && p.quantity !== null ? p.quantity : 0;

            const nameCell = document.createElement("td");
            nameCell.textContent = pharmacyName;

            const addressCell = document.createElement("td");
            addressCell.textContent = address;

            const priceCell = document.createElement("td");
            priceCell.textContent = price;

            const quantityCell = document.createElement("td");
            quantityCell.textContent = quantity;

            tr.appendChild(nameCell);
            tr.appendChild(addressCell);
            tr.appendChild(priceCell);
            tr.appendChild(quantityCell);

            tbody.appendChild(tr);
        });
    } else {
        console.log("Нет данных об аптеках для этого лекарства");
        const tr = document.createElement("tr");
        const td = document.createElement("td");
        td.colSpan = 4;
        td.textContent = "Нет информации о наличии в аптеках";
        tr.appendChild(td);
        tbody.appendChild(tr);
    }
    document.getElementById("medicineModal").style.display = "flex";
}

function closeModal() {
    document.getElementById("medicineModal").style.display = "none";
}

function goToProfile() {
    window.location.href = "/account.jsp";
}

function handleKeyPress(event) {
    if (event.key === 'Enter') {
        searchMedicine();
    }
}

function goToUsers() {
    window.location.href = "/admin.jsp";
}
</script>
</body>
</html>