package org.example.controller.pharmacist;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.dto.SaleFullDetails;
import org.example.service.IMedicineService;
import org.example.service.ISaleProcessingService;
import org.example.factory.ConcreteServiceFactory;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/auth/sale")
public class SaleDetailsServlet extends HttpServlet {
    private ISaleProcessingService saleService;
    private IMedicineService medicineService;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void init() {
        try {
            ConcreteServiceFactory factory = ConcreteServiceFactory.getInstance();
            this.saleService = factory.createSaleProcessingService();
            this.medicineService = factory.createMedicineService();

            mapper.registerModule(new JavaTimeModule());
        } catch (Exception e) {
            throw new RuntimeException("Failed to init SaleDetailsServlet via Factory", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long pharmacistId = (Long) req.getSession().getAttribute("userId");
        if (pharmacistId == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User not authenticated.");
            return;
        }

        try {
            Long pharmacyId = medicineService.getPharmacyIdByPharmacistId(pharmacistId);

            if (pharmacyId == null) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Pharmacist is not linked to any pharmacy.");
                return;
            }

            var medicineList = medicineService.getPharmacyMedicinesByPharmacyId(pharmacyId);
            String medicineListJson = mapper.writeValueAsString(medicineList);

            req.setAttribute("medicineListJson", medicineListJson);
            req.setAttribute("medicineList", medicineList);

            String saleIdParam = req.getParameter("id");

            if (saleIdParam != null && !saleIdParam.isEmpty()) {
                try {
                    long saleId = Long.parseLong(saleIdParam);

                    SaleFullDetails details = saleService.getFullSaleDetails(saleId);

                    req.setAttribute("editSaleId", details.id());
                    req.setAttribute("editClientId", details.clientId());

                    String itemsJson = mapper.writeValueAsString(details.items());
                    req.setAttribute("existingItemsJson", itemsJson);

                } catch (NumberFormatException e) {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid Sale ID format.");
                    return;
                } catch (RuntimeException e) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
                    return;
                }
            }

            RequestDispatcher dispatcher = req.getRequestDispatcher("/sale.jsp");
            dispatcher.forward(req, resp);

        } catch (Exception e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Server error: " + e.getMessage());
        }
    }
}