package org.example.controller.pharmacist;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.entity.Sale;
import org.example.entity.SaleItem;
import org.example.service.ISaleProcessingService;
import org.example.factory.ConcreteServiceFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/api/auth/sale/create")
public class SaleCreateServlet extends HttpServlet {
    private ISaleProcessingService saleProcessingService;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void init() {
        try {
            this.saleProcessingService = ConcreteServiceFactory.getInstance().createSaleProcessingService();
        } catch (Exception e) {
            throw new RuntimeException("Failed to init SaleCreateServlet via Factory", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            var json = mapper.readTree(req.getInputStream());

            if (!json.has("pharmacistId") || !json.has("items")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Missing required fields (pharmacistId, items)\"}");
                return;
            }

            long pharmacistId = json.get("pharmacistId").asLong();
            long clientId = json.get("clientId").asLong();

            Sale sale = new Sale();
            sale.setPharmacistId(pharmacistId);
            sale.setClientId(clientId);

            var itemsNode = json.get("items");
            if (!itemsNode.isArray() || itemsNode.isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Items list is required and cannot be empty\"}");
                return;
            }

            List<SaleItem> items = new ArrayList<>();
            for (var node : itemsNode) {
                SaleItem item = new SaleItem();
                item.setPmId(node.get("pmId").asLong());
                item.setMedicineId(node.get("medicineId").asLong());
                item.setQuantity(node.get("quantity").asInt());

                if (node.has("prescriptionInfo")) {
                    item.setPrescriptionInfo(node.get("prescriptionInfo").asText());
                }
                items.add(item);
            }

            Long saleId = saleProcessingService.createSale(sale, items);

            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write("{\"saleId\":" + saleId + "}");

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}