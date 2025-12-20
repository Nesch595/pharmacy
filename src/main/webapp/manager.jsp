<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Статистика продаж</title>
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
            flex-wrap: wrap;
            gap: 15px;
            margin-bottom: 25px;
            padding: 20px;
            border-radius: 14px;
            background: rgba(255,255,255,0.95);
            box-shadow: 0 6px 15px rgba(0,0,0,0.07);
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
            background: #1e88e5;
            border: none;
            border-radius: 10px;
            color: white;
            cursor: pointer;
            transition: 0.3s;
            font-weight: bold;
        }
        button.action-btn:hover { background: #176fbd; }

        .stats-summary {
            display: flex;
            gap: 20px;
            margin-bottom: 20px;
        }

        .summary-card {
            flex: 1;
            background: linear-gradient(135deg, #6b7dff, #32408f);
            color: white;
            padding: 20px;
            border-radius: 14px;
            box-shadow: 0 4px 10px rgba(0,0,0,0.2);
            text-align: center;
        }
        .summary-card h3 { margin: 0 0 10px 0; font-size: 16px; opacity: 0.9; }
        .summary-card span { font-size: 24px; font-weight: bold; }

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
            cursor: pointer; /* Указываем, что можно кликать для сортировки */
            user-select: none;
        }

        th:hover {
            background: linear-gradient(90deg, #176fbd, #0d47a1);
        }

        td {
            padding: 12px;
            border-bottom: 1px solid #ddd;
            background: rgba(255,255,255,0.9);
            text-align: center;
        }

        tr:nth-child(even) td { background: #f9f9f9; }
        tr:hover td { background: #e4e7ff; }

        .sum-amount {
            font-weight: bold;
        }

        .hidden { display: none; }
    </style>
</head>
<body>

<header>
    <div>
        <button class="home-btn" onclick="location.href='/home.jsp'">Главная</button>
    </div>
    <h1>Статистика аптеки</h1>
    <div class="profile-icon" onclick="location.href='/account.jsp'">М</div>
</header>

<div class="container">
    <form onsubmit="return false;">
    <div class="controls-box">
        <div>
            <label>Период:</label>
            <select id="modeSelect" onchange="toggleInputs()" autocomplete="off">
                <option value="period">Произвольный период</option>
                <option value="day">Конкретный день</option>
                <option value="week">Неделя</option>
                <option value="month" selected>Месяц</option>
            </select>
        </div>

        <div id="periodInputs">
            <label>С:</label>
            <input type="datetime-local" id="fromDate">
            <label>По:</label>
            <input type="datetime-local" id="toDate">
        </div>

        <div id="dayInput" class="hidden">
            <label>Дата:</label>
            <input type="date" id="singleDate">
        </div>

        <div id="monthInputs" class="hidden">
            <label>Год:</label>
            <input type="number" id="yearInput" value="2023" style="width: 80px;">
            <label>Месяц:</label>
            <select id="monthSelect">
                <option value="1">Январь</option>
                <option value="2">Февраль</option>
                <option value="3">Март</option>
                <option value="4">Апрель</option>
                <option value="5">Май</option>
                <option value="6">Июнь</option>
                <option value="7">Июль</option>
                <option value="8">Август</option>
                <option value="9">Сентябрь</option>
                <option value="10">Октябрь</option>
                <option value="11">Ноябрь</option>
                <option value="12">Декабрь</option>
            </select>
        </div>

        <div style="margin-left: auto; display: flex; align-items: center; gap: 10px;">
             <label>Сортировать по:</label>
             <select id="sortSelect" onchange="applySort()">
                 <option value="dateDesc">Времени (Сначала новые)</option>
                 <option value="dateAsc">Времени (Сначала старые)</option>
                 <option value="sumDesc">Сумме (По убыванию)</option>
                 <option value="sumAsc">Сумме (По возрастанию)</option>
             </select>
        </div>

        <button class="action-btn" onclick="loadStats()">Показать</button>
    </div>

    <div class="stats-summary">
        <div class="summary-card">
            <h3>Всего продаж</h3>
            <span id="totalSalesCount">0</span>
        </div>
        <div class="summary-card">
            <h3>Общая выручка</h3>
            <span id="totalRevenue">0.00 BYN</span>
        </div>
    </div>

    <table>
            <thead>
            <tr>
                <th>ID Чека</th>
                <th>ID Фармацевта</th>
                <th onclick="changeSort('date')">Дата / Время</th>
                <th onclick="changeSort('sum')">Сумма чека</th>
            </tr>
            </thead>
            <tbody id="statsTableBody">
            </tbody>
        </table>
</div>

<script>
    const currentPharmacyId = <%= session.getAttribute("managerPharmacyId") %>;
    let currentData = [];

    function toggleInputs() {
        const mode = document.getElementById('modeSelect').value;
        document.getElementById('periodInputs').classList.add('hidden');
        document.getElementById('dayInput').classList.add('hidden');
        document.getElementById('monthInputs').classList.add('hidden');

        if (mode === 'period') document.getElementById('periodInputs').classList.remove('hidden');
        if (mode === 'day' || mode === 'week') document.getElementById('dayInput').classList.remove('hidden');
        if (mode === 'month') document.getElementById('monthInputs').classList.remove('hidden');
    }

    async function loadStats() {
        const targetMode = document.getElementById('modeSelect').value || 'month';

        const formData = new FormData();
        formData.append('statsMode', targetMode);

        let year, month;
        let singleDate;
        let from, to;

        if (targetMode === 'day' || targetMode === 'week') {
            const singleDateInput = document.querySelector('#dayInput input[type="date"]');
            singleDate = singleDateInput ? singleDateInput.value : null;

            if (!singleDate) return alert(`Выберите дату для режима ${targetMode}`);
            formData.append('date', singleDate);

        } else if (targetMode === 'month') {
            const yearInput = document.querySelector('#monthInputs input[type="number"]');
            const monthSelect = document.querySelector('#monthInputs select');

            year = yearInput ? yearInput.value : new Date().getFullYear();
            month = monthSelect ? monthSelect.value : new Date().getMonth() + 1;

            formData.append('year', year);
            formData.append('month', month);

        } else if (targetMode === 'period') {
            const dateInputs = document.querySelectorAll('#periodInputs input[type="datetime-local"]');
            from = dateInputs[0] ? dateInputs[0].value : null;
            to = dateInputs[1] ? dateInputs[1].value : null;

            if (!from || !to) return alert("Выберите начало и конец периода");
            formData.append('from', from);
            formData.append('to', to);
        }

        try {
            const res = await fetch('/api/auth/sale/stats', {
                method: 'POST',
                body: new URLSearchParams(formData)
            });
            if (!res.ok) {
                const text = await res.text();
                throw new Error(text);
            }
            const data = await res.json();

            if (!data || !data.stats || !Array.isArray(data.sales)) {
                throw new Error("Сервер вернул некорректный или неожиданный формат данных.");
            }

            const overallStats = data.stats;
            const salesList = data.sales.filter(item => item != null);

            updateSummary([overallStats]);

            currentData = salesList.map(sale => {
                let formattedDate = '—';
                if (sale.saleDate && String(sale.saleDate).trim() !== '') {
                    try {
                        const saleDate = new Date(sale.saleDate);
                        formattedDate = saleDate.toLocaleString('ru-RU');
                    } catch (e) {
                        console.error("Ошибка форматирования даты для чека ID:", sale.id, e);
                    }
                }
                const saleId = sale.id ?? '—';
                const pharmacistId = sale.pharmacistId ?? '—';

            const saleAmount = parseFloat(sale.totalAmount) || 0;

            return {
                id: String(saleId),
                pharmacistId: String(pharmacistId),
                date: formattedDate,
                salesCount: 1,
                totalAmount: saleAmount
            };
            });
            applySort();
        } catch (e) {
            console.error(e);
            const errorMsg = e.message.includes('JSON') ? "Ошибка формата данных с сервера." : e.message;
            document.getElementById('statsTableBody').innerHTML = `<tr><td colspan="4" style="color:red">Ошибка: ${errorMsg}</td></tr>`;
        }
    }

    function updateSummary(data) {
        let totalCount = 0;
        let totalSum = 0;

        data.forEach(item => {
            totalCount += (item.salesCount || item.count || 0);
            totalSum += (item.totalAmount || item.sum || item.totalMoney || 0);
        });

        document.getElementById('totalSalesCount').textContent = totalCount;
        const formattedSum = totalSum.toFixed(2).toLocaleString('ru-RU');
        document.getElementById('totalRevenue').textContent = formattedSum + ' BYN';
    }

    function applySort() {
        const sortMode = document.getElementById('sortSelect').value;

        currentData.sort((a, b) => {
            if (currentData.length <= 1) return 0;

            const dateA = new Date(a.date || a.periodStart);
            const dateB = new Date(b.date || b.periodStart);

            const sumA = a.totalAmount || a.sum || a.totalMoney || 0;
            const sumB = b.totalAmount || b.sum || a.totalMoney || 0;

            if (sumA !== sumB) {
                return sortMode.includes('sum') ? (sortMode === 'sumDesc' ? sumB - sumA : sumA - sumB) : 0;
            }

            return sortMode.includes('date') ? (sortMode === 'dateDesc' ? dateB - dateA : dateA - dateB) : 0;
        });

        renderTable();
    }

    function changeSort(type) {
        const select = document.getElementById('sortSelect');
        if (type === 'sum') {
            select.value = select.value === 'sumDesc' ? 'sumAsc' : 'sumDesc';
        } else {
            select.value = select.value === 'dateDesc' ? 'dateAsc' : 'dateDesc';
        }
        applySort();
    }

    function renderTable() {
        const tbody = document.getElementById('statsTableBody');
        tbody.innerHTML = '';

        const numberOfColumns = 4;

        if (currentData.length === 0) {
            tbody.innerHTML = `<tr><td colspan="${numberOfColumns}">Нет данных за выбранный период</td></tr>`;
            return;
        }

        currentData.forEach(item => {
            const tr = document.createElement('tr');
            let dateStr = item.date ?? '—';
            let saleId = item.id ?? '—';
            let pharmacistId = item.pharmacistId ?? '—';
            let sumValue = item.totalAmount ?? 0;

            if (typeof sumValue !== 'number') {
                sumValue = parseFloat(sumValue) || 0;
            }

            let formattedSum = sumValue.toFixed(2);
            formattedSum = formattedSum.replace('.', ',');
            let sumText = formattedSum + ' BYN';

            const tdId = document.createElement('td');
            tdId.textContent = saleId;
            const tdPharmacistId = document.createElement('td');
            tdPharmacistId.textContent = pharmacistId;
            const tdDate = document.createElement('td');
            tdDate.textContent = dateStr;
            const tdSum = document.createElement('td');
            tdSum.textContent = sumText;
            tdSum.classList.add('sum-amount');
            tr.append(tdId, tdPharmacistId, tdDate, tdSum);
            tbody.appendChild(tr);
        });
    }

    function initPage() {
            const now = new Date();
            const year = now.getFullYear();
            const month = now.getMonth() + 1;

            document.getElementById('singleDate').valueAsDate = now;

            document.getElementById('yearInput').value = year;
            document.getElementById('monthSelect').value = month.toString();

            toggleInputs();
        };
    initPage();
</script>
</body>
</html>