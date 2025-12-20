<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ page import="org.example.dto.PharmacyMedicineDisplay" %>
<%
    response.setHeader("Cache-Control","no-cache, no-store, must-revalidate");
    response.setHeader("Pragma","no-cache");
    response.setDateHeader("Expires", 0);
%>
<!DOCTYPE html>

<html lang="ru">
<head>
   <meta charset="UTF-8">
       <title>
           <c:choose>
               <c:when test="${editSaleId != null and editSaleId != 0}">
                   Редактирование продажи #${editSaleId}
               </c:when>
               <c:otherwise>
                   Новая продажа
               </c:otherwise>
           </c:choose>
       </title>
   <style>
        body {
            margin: 0;
            font-family: "Segoe UI", sans-serif;
            background: linear-gradient(135deg, #9db4ff, #c7d0ff, #e9efff);
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
        }

        .modal-container {
            width: 100%;
            max-width: 900px;
            background: rgba(255,255,255,0.95);
            padding: 30px;
            border-radius: 18px;
            box-shadow: 0 10px 25px rgba(0,0,0,0.15);
            position: relative;
        }

        h2 {
            margin-top: 0;
            color: #32408f;
        }

        .form-row {
            display: flex;
            gap: 20px;
            margin-bottom: 20px;
            align-items: center;
        }

        label {
            font-weight: bold;
            color: #32408f;
            min-width: 100px;
        }

        input[type="number"], input[type="text"], select {
            padding: 10px;
            border-radius: 8px;
            border: 1px solid #ccc;
            width: 100%;
            font-size: 14px;
        }

        .items-table {
            width: 100%;
            border-collapse: collapse;
            margin-bottom: 20px;
            background: white;
            border-radius: 10px;
            overflow: hidden;
            box-shadow: 0 2px 8px rgba(0,0,0,0.05);
        }

        .items-table th {
            background: linear-gradient(90deg, #1e88e5, #1565c0);
            color: white;
            padding: 12px;
            text-align: left;
            font-size: 14px;
        }

        .items-table td {
            padding: 8px;
            border-bottom: 1px solid #eee;
            vertical-align: middle;
        }
        .items-table tr:last-child td { border-bottom: none; }


        .action-btn {
            padding: 10px 20px;
            border-radius: 10px;
            border: none;
            cursor: pointer;
            font-weight: bold;
            color: white;
            transition: 0.3s;
        }

        .btn-green { background: #43a047; }
        .btn-green:hover { background: #2e7d32; }

        .btn-blue { background: #1e88e5; }
        .btn-blue:hover { background: #1565c0; }

        .btn-red { background: #e53935; padding: 6px 12px; font-size: 13px; border-radius: 8px; }
        .btn-red:hover { background: #b71c1c; }

        .btn-back { background: #757575; text-decoration: none; display: inline-block; text-align: center;}
        .btn-back:hover { background: #616161; }

        .total-box {
            text-align: right;
            font-size: 1.3em;
            font-weight: bold;
            color: #32408f;
            margin-top: 20px;
            border-top: 2px solid #ddd;
            padding-top: 10px;
        }

        .hidden { display: none; }
    </style>
</head>
<body>

<div class="modal-container">
    <div style="display:flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
        <h2>
            <c:choose>
                <c:when test="${editSaleId != null and editSaleId != 0}">
                    Редактирование продажи #${editSaleId}
                </c:when>
                <c:otherwise>
                    Добавить оплату (Новая продажа)
                </c:otherwise>
            </c:choose>
        </h2>
        <a href="/pharmacist.jsp" class="action-btn btn-back">Назад к продажам</a>
    </div>

    <div class="form-row">
        <label>ID Клиента:</label>
        <input type="number"
               id="clientId"
               value="${editClientId}"
               min="0"
               placeholder="0 для анонима"
               style="width:150px">
    </div>

    <select id="medTemplate" class="hidden">
        <option value="0" data-pmid="0" data-price="0" data-medid="0" data-qty="0">
            Выберите лекарство
        </option>
    </select>

    <table class="items-table">
        <thead>
        <tr>
            <th>Лекарство</th>
            <th>Цена</th>
            <th>Кол-во</th>
            <th>Рецепт</th>
            <th>Сумма</th>
            <th></th>
        </tr>
        </thead>
        <tbody id="itemsBody"></tbody>
    </table>

    <button type="button" class="action-btn btn-blue" onclick="addItemRow()">
        + Добавить позицию
    </button>

    <div class="total-box">
        Итого: <span id="grandTotal">0.00</span> BYN
    </div>

    <div style="text-align:right;margin-top:20px">
        <button class="action-btn btn-green" onclick="submitSale()">Сохранить</button>
    </div>
</div>
<script>
    const rawJsonString = '${empty medicineListJson ? "[]" : medicineListJson}';
    const isEdit = '${editSaleId != null && editSaleId != 0 ? "true" : "false"}';
    const saleId = '${editSaleId == null ? "null" : editSaleId}';
    const pharmacistId = '${sessionScope.userId == null ? "null" : sessionScope.userId}';

    let availableMedicines = [];
    let existingItems = [];

    try {
        const rawExistingItems = JSON.parse('${empty existingItemsJson ? "[]" : existingItemsJson}');
        existingItems = rawExistingItems.map(item => ({...item}));
    } catch (e) {
        console.error("Ошибка парсинга existingItemsJson:", e);
    }

    try {
        const rawData = JSON.parse(rawJsonString);
        availableMedicines = JSON.parse(JSON.stringify(rawData));
    } catch (e) {
        console.error("JSON Parse FAILED:", e.message);
        availableMedicines = [];
    }
    function generateMedicineOptions(medicines) {
        const template = document.getElementById('medTemplate');
        while (template.options.length > 1) {
            template.remove(1);
        }

        let generatedCount = 0;

        for (const m of medicines) {

            const pmId = m.id_pm;

            if (!pmId || pmId === 0) {
                 continue;
            }

            const option = document.createElement('option');

            option.value = pmId;
            option.setAttribute('data-price', m.med_price || 0);
            option.setAttribute('data-medid', m.id_med || 0);
            option.setAttribute('data-qty', m.qty_avail || 0);
            const name = m.med_name || 'Неизвестное лекарство';
            const quantity = m.qty_avail || 0;
            const priceFormatted = (m.med_price || 0).toFixed(2);

            option.textContent = name +
                                 ' (На складе: ' + quantity + ') – ' +
                                 priceFormatted + ' BYN';

            template.appendChild(option);
            generatedCount++;
        }
        console.log("Сгенерировано " + generatedCount + " опций через JavaScript. (Шаблон SELECT теперь заполнен)");
    }

    generateMedicineOptions(availableMedicines);

    document.addEventListener('DOMContentLoaded', function() {
        const pharmacistIdNum = pharmacistId === 'null' ? null : parseInt(pharmacistId);

        if (!pharmacistIdNum) {
            alert("Ошибка: Не удалось получить ID фармацевта из сессии.");
            return;
        }

        if (existingItems.length > 0) {
            existingItems.forEach(item => addItemRow(item));
        } else {
            addItemRow();
        }
        calculateTotal();
    });

    function addItemRow(data = null) {
    const tbody = document.getElementById('itemsBody');
    const tr = document.createElement('tr');
    const template = document.getElementById('medTemplate');

    const newSelect = document.createElement('select');
    newSelect.className = 'med-select';
    newSelect.onchange = function() { onMedChange(this); };

    Array.from(template.options).forEach(option => {
        newSelect.appendChild(option.cloneNode(true));
    });

    const rowHtml = `
        <td>
            <input type="hidden" class="med-id-hidden">
            <input type="hidden" class="item-id-hidden">
            <input type="hidden" class="pm-id-hidden">
            <input type="hidden" class="max-qty-hidden">
            <input type="hidden" class="original-qty-hidden"> </td>
        <td style="text-align: right;"><span class="price-display">0.00</span> BYN</td>
        <td>
            <input type="number" class="qty-input" min="1" value="1" oninput="rowCalc(this)" style="width: 60px; text-align: center;">
        </td>
        <td>
            <input type="text" class="presc-input" placeholder="№ рецепта/инфо">
        </td>
        <td style="text-align: right;"><span class="subtotal-display">0.00</span> BYN</td>
        <td style="text-align: center;">
            <button type="button" class="action-btn btn-red" onclick="removeRow(this)">X</button>
        </td>
    `;

    tr.innerHTML = rowHtml;

    const tdForSelect = tr.querySelector('td');
    tdForSelect.insertBefore(newSelect, tdForSelect.firstChild);

    tbody.appendChild(tr);
        if (data) {
            const select = tr.querySelector('.med-select');
            const qtyInput = tr.querySelector('.qty-input');
            const prescInput = tr.querySelector('.presc-input');
            const itemIdInput = tr.querySelector('.item-id-hidden');
            const pmIdInput = tr.querySelector('.pm-id-hidden');
            const medIdInput = tr.querySelector('.med-id-hidden');
            const originalQtyInput = tr.querySelector('.original-qty-hidden');

            pmIdInput.value = data.pmId;
            medIdInput.value = data.medicineId;

            const option = Array.from(select.options).find(opt => opt.value === String(data.pmId));

            if (option) {
                     select.value = data.pmId;
                } else {
                     tr.querySelector('.price-display').innerText = parseFloat(data.price).toFixed(2);
                     tr.querySelector('.max-qty-hidden').value = data.quantity;
                }

            qtyInput.value = data.quantity;
            originalQtyInput.value = data.quantity;

            if(data.prescriptionInfo) prescInput.value = data.prescriptionInfo;
            if(data.id) itemIdInput.value = data.id;

            if (option) {
                onMedChange(select);
            } else {
                rowCalc(select);
            }
        }
    }

    function onMedChange(selectElem) {
        const tr = selectElem.closest('tr');
        const option = selectElem.options[selectElem.selectedIndex];

        const price = parseFloat(option.getAttribute('data-price')) || 0;
        const medId = option.getAttribute('data-medid');
        const pmId = option.getAttribute('data-pmid');
        const maxQty = parseInt(option.getAttribute('data-qty')) || 0;

        tr.querySelector('.price-display').innerText = price.toFixed(2);
        tr.querySelector('.med-id-hidden').value = medId;
        tr.querySelector('.pm-id-hidden').value = pmId;
        tr.querySelector('.max-qty-hidden').value = maxQty;

        const qtyInput = tr.querySelector('.qty-input');
        qtyInput.setAttribute('max', maxQty);

        rowCalc(selectElem);
    }

    function rowCalc(element) {
        const tr = element.closest('tr');
        const price = parseFloat(tr.querySelector('.price-display').innerText) || 0;
        let qty = parseInt(tr.querySelector('.qty-input').value) || 0;
        const maxQtyAvailable = parseInt(tr.querySelector('.max-qty-hidden').value) || Infinity;

        const originalQty = parseInt(tr.querySelector('.original-qty-hidden').value) || 0;
        const effectiveLimit = maxQtyAvailable + originalQty;

        if (qty > effectiveLimit) {
            qty = effectiveLimit;
            tr.querySelector('.qty-input').value = effectiveLimit;
            alert(`Доступно только ${effectiveLimit} шт. (С учетом вашей старой позиции).`);
        }
        if (qty < 1) {
            qty = 1;
            tr.querySelector('.qty-input').value = 1;
        }

        const subtotal = price * qty;
        tr.querySelector('.subtotal-display').innerText = subtotal.toFixed(2);

        calculateTotal();
    }

    function calculateTotal() {
        let total = 0;
        document.querySelectorAll('.subtotal-display').forEach(span => {
            total += parseFloat(span.innerText);
        });
        document.getElementById('grandTotal').innerText = total.toFixed(2);
    }

    function removeRow(btn) {
        const tr = btn.closest('tr');
        tr.remove();
        calculateTotal();
    }

    async function submitSale() {
        const clientId = document.getElementById('clientId').value || 0;
        const rows = document.querySelectorAll('#itemsBody tr');

        const items = [];
        let error = false;

        const isEditBool = isEdit === 'true';
        const saleIdNum = saleId === 'null' ? null : parseInt(saleId);
        const pharmacistIdNum = pharmacistId === 'null' ? null : parseInt(pharmacistId);
        rows.forEach(tr => {
            const pmSelect = tr.querySelector('.med-select');
            const pmIdHidden = tr.querySelector('.pm-id-hidden');
            const medicineId = tr.querySelector('.med-id-hidden').value;
            const quantity = parseInt(tr.querySelector('.qty-input').value);
            const prescription = tr.querySelector('.presc-input').value;
            const itemId = tr.querySelector('.item-id-hidden').value;

            const currentPmId = pmSelect.value !== "0" ? pmSelect.value : pmIdHidden.value;

            const pmIdNum = parseInt(currentPmId);

            if (pmIdNum <= 0 || isNaN(pmIdNum) || quantity <= 0) {

                if (quantity <= 0) {
                    error = true;
                    return;
                }
                return;
            }

            const itemObj = {
                pmId: pmIdNum,
                medicineId: parseInt(medicineId),
                quantity: quantity,
                prescriptionInfo: prescription
            };

            if (isEditBool && itemId) {
                itemObj.id = parseInt(itemId);
            }

            items.push(itemObj);
        });

        if (error) {
            return;
        }
        if (items.length === 0) {
            return;
        }

        const payload = {
            pharmacistId: pharmacistIdNum,
            clientId: parseInt(clientId),
            items: items
        };

        const url = isEditBool ? '/api/auth/sale/edit' : '/api/auth/sale/create';
        if (isEditBool) {
             payload.id = saleIdNum;
        }

        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            if (response.ok) {
                window.location.href = '/pharmacist.jsp';
            } else {
                const text = await response.text();
            }
        } catch (e) {
            console.error(e);
        }
    }
</script>
</html>