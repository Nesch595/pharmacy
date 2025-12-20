package org.example.controller.pharmacist;

import org.example.service.ISaleProcessingService;
import org.example.factory.ConcreteServiceFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/auth/sale/delete")
public class SaleDeleteServlet extends HttpServlet {
    private ISaleProcessingService saleProcessingService;

    @Override
    public void init() {
        try {
            this.saleProcessingService = ConcreteServiceFactory.getInstance().createSaleProcessingService();
        } catch (Exception e) {
            throw new RuntimeException("Failed to init SaleDeleteServlet via Factory", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String saleIdStr = req.getParameter("id");

        if (saleIdStr == null || saleIdStr.isBlank()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Sale ID is required\"}");
            return;
        }

        try {
            Long saleId = Long.parseLong(saleIdStr);
            saleProcessingService.deleteSale(saleId);

            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write("{\"success\":true, \"saleId\":" + saleId + "}");

        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Invalid Sale ID format\"}");
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}