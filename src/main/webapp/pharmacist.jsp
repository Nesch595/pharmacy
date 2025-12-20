<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    response.setHeader("Cache-Control","no-cache, no-store, must-revalidate");
    response.setHeader("Pragma","no-cache");
    response.setDateHeader("Expires", 0);
%>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Продажи</title>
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
        .profile-icon:hover { background: #5f72f0; }

        .home-btn {padding: 10px 20px;
                    border-radius: 14px;
                    border: none;
                    background: #6b7dff;
                    color: white;
                    cursor: pointer;
                    margin-right: 20px;
                    transition: 0.3s;}
        .home-btn:hover { background: #5f72f0; }

        .container {
            max-width: 1100px;
            margin: 40px auto;
            background: rgba(255,255,255,0.9);
            padding: 25px;
            border-radius: 18px;
            box-shadow: 0 10px 22px rgba(0,0,0,0.12);
        }

        .controls-box {
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 15px;
            margin-bottom: 25px;
            padding: 20px;
            border-radius: 14px;
            background: rgba(255,255,255,0.95);
            box-shadow: 0 6px 15px rgba(0,0,0,0.07);
        }

        .search-group {
            display: flex;
            gap: 10px;
            align-items: center;
        }

        label {
            font-weight: bold;
            color: #32408f;
            margin-right: 5px;
        }

        input, select {
            padding: 10px 12px;
            border-radius: 10px;
            border: 1px solid #c8c8c8;
            outline: none;
            font-size: 14px;
        }

        button.action-btn {
            padding: 10px 18px;
            background: #1e88e5; /* Синий */
            border: none;
            border-radius: 10px;
            color: white;
            cursor: pointer;
            transition: 0.3s;
            font-weight: bold;
            text-decoration: none;
            display: inline-block;
        }

        button.action-btn:hover { background: #176fbd; }

        button.add-btn { background: #43a047; }
        button.add-btn:hover { background: #2e7d32; }

        button.delete-btn {
            background: #e53935;
            padding: 6px 12px;
            font-size: 13px;
        }
        button.delete-btn:hover { background: #b71c1c; }

        button.edit-btn {
            background: #fb8c00;
            padding: 6px 12px;
            font-size: 13px;
            margin-right: 5px;
        }
        button.edit-btn:hover { background: #ef6c00; }

        table {
            width: 100%;
            border-collapse: collapse;
            background: white;
            border-radius: 16px;
            overflow: hidden;
            box-shadow: 0 4px 12px rgba(0,0,0,0.08);
        }

        th {
            background: linear-gradient(90deg, #1e88e5, #1565c0);
            color: white;
            padding: 14px;
            font-size: 15px;
            text-align: left;
        }

        td {
            padding: 12px;
            border-bottom: 1px solid #ddd;
            background: rgba(255,255,255,0.9);
            color: #333;
            text-align: center;
        }
        td:first-child, th:first-child { text-align: left; }

        tr:nth-child(even) td { background: #f9f9f9; }
        tr:hover td { background: #e4e7ff; }

        .empty-message {
            text-align: center;
            padding: 20px;
            color: #777;
            font-style: italic;
        }
        .sum-amount {
            font-weight: bold;
        }
    </style>
</head>
<body>

<header>
    <h1>Продажи</h1>
    <div>
        <button class="home-btn" onclick="location.href='/home.jsp'">Главная</button>
    </div>
    <div class="profile-icon" onclick="location.href='/account.jsp'">Ф</div>
</header>

<div class="container">
    <div class="controls-box">
        <div class="search-group">
            <label>Найти по времени:</label>
            <input type="date" id="searchDate" onchange="filterSales()">
            <button class="action-btn" onclick="clearFilter()">Сброс</button>
        </div>

        <button class="action-btn add-btn" onclick="location.href='/api/auth/sale'">
            + Добавить продажу
        </button>
    </div>

    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>ID Клиента</th>
            <th>Дата</th>
            <th>Сумма</th>
            <th>Действия</th>
        </tr>
        </thead>
        <tbody id="salesTableBody"></tbody>
    </table>

    <div id="loading" class="empty-message">
        Загрузка ваших продаж...
    </div>
</div>

<script>
    const pharmacistId = "<%= session.getAttribute("userId") != null ? session.getAttribute("userId") : "" %>";
    if (!pharmacistId) {
        alert('ID фармацевта не определен в сессии!');
    } else {
        loadSales();
    }
    let allSales = [];

    async function loadSales() {
        const loadingDiv = document.getElementById('loading');
        loadingDiv.style.display = 'block';

        try {
            const response = await fetch('/api/auth/sale/list');

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(`Ошибка загрузки данных: ${response.status} - ${errorText}`);
            }

            const statsWithSales = await response.json();

            const salesList = (statsWithSales.sales || []).filter(sale => sale != null);

            allSales = salesList.map(sale => ({
                id: sale.id ?? '—',
                clientId: sale.clientId ?? '—',
                pharmacistId: sale.pharmacistId ?? '—',
                saleDate: sale.saleDate ? new Date(sale.saleDate).toLocaleString('ru-RU') : '—',
                totalAmount: sale.totalAmount != null ? parseFloat(sale.totalAmount).toFixed(2) : '0.00'
            }));

            renderTable(allSales);
        } catch (err) {
            console.error(err);
            alert('Не удалось загрузить список продаж. ' + err.message);
        } finally {
             loadingDiv.style.display = 'none';
        }
    }

    function renderTable(sales) {
        const tbody = document.getElementById('salesTableBody');
        if (!tbody) return;

        tbody.innerHTML = '';

        const numberOfColumns = 5;

        if (sales.length === 0) {
            tbody.innerHTML = `<tr><td colspan="${numberOfColumns}" class="empty-message">Нет продаж за выбранный период.</td></tr>`;
            return;
        }

        sales.forEach(sale => {
            const tr = document.createElement('tr');
            id: String(sale.id ?? '').trim() || '—'
            let saleId = sale.id;

            console.log("Sale ID for button:", saleId);

            let clientId = sale.clientId ?? '—';
            let saleDate = sale.saleDate ?? '—';
            let sumValue = sale.totalAmount ?? 0;
            if (typeof sumValue !== 'number') {
                sumValue = parseFloat(sumValue) || 0;
            }
            let formattedSum = sumValue.toFixed(2);
            formattedSum = formattedSum.replace('.', ',');
            let sumText = formattedSum + ' BYN';
            const tdId = document.createElement('td');
            tdId.textContent = saleId;
            tdId.style.textAlign = 'left';
            const tdClientId = document.createElement('td');
            tdClientId.textContent = clientId;
            const tdDate = document.createElement('td');
            tdDate.textContent = saleDate;
            const tdSum = document.createElement('td');
            tdSum.textContent = sumText;
            tdSum.classList.add('sum-amount');
            const tdActions = document.createElement('td');
            tdActions.style.textAlign = 'center';
            if (saleId !== '—') {
                tdActions.innerHTML =
                    '<button class="action-btn edit-btn" onclick="redirectToEdit(\'' + saleId + '\')">Изменить</button>' +
                    '<button class="action-btn delete-btn" onclick="deleteSale(\'' + saleId + '\')">Удалить</button>';
            } else {
                 tdActions.innerHTML = '<span style="color:#777; font-style: italic; font-size: 13px;">Ошибка ID</span>';
            }
            tr.append(tdId, tdClientId, tdDate, tdSum, tdActions);
            tbody.appendChild(tr);
        });
    }

    function redirectToEdit(id) {
        const cleanId = String(id).trim();
        console.log("Attempting to redirect with ID:", id, "Type:", typeof id); // <-- НОВЫЙ ВЫВОД ПРИ КЛИКЕ

        if (id && id !== '—') {
            window.location.href = '/api/auth/sale?id=' + id;
        } else {
            alert('Невозможно изменить продажу: ID недействителен.');
        }
    }

    function filterSales() {
        const dateInput = document.getElementById('searchDate').value;
        if (!dateInput) {
            renderTable(allSales);
            return;
        }

        const filtered = allSales.filter(sale => {
            if (!sale.saleDate || sale.saleDate === '—') return false;
            const saleDatePart = sale.saleDate.split(',')[0];
            const [day, month, year] = saleDatePart.split('.');
            const isoDatePart = `${year}-${month}-${day}`;
            return isoDatePart === dateInput;
        });
        renderTable(filtered);
    }

    function clearFilter() {
        document.getElementById('searchDate').value = '';
        renderTable(allSales);
    }

    async function deleteSale(id) {
        if (id === '—') {
            alert('Невозможно удалить продажу с неопределенным ID.');
            return;
        }
        if (!confirm(`Вы уверены, что хотите удалить продажу #${id}?`)) return;

        try {
            const res = await fetch('/api/auth/sale/delete?id=' + id, { method: 'POST' });

            if (res.ok) {
                allSales = allSales.filter(s => s.id !== id);
                filterSales();
            } else {
                const text = await res.text();
                alert(`Ошибка при удалении продажи: ${text}`);
            }
        } catch (e) {
            alert('Ошибка сети или сервера при удалении.');
        }
    }
</script>
</body>
</html>