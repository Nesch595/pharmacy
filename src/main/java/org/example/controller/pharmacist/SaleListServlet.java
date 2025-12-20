package org.example.controller.pharmacist;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.example.service.ISaleProcessingService;
import org.example.factory.ConcreteServiceFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/auth/sale/list")
public class SaleListServlet extends HttpServlet {
    private ISaleProcessingService saleProcessingService;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void init() {
        try {
            this.saleProcessingService = ConcreteServiceFactory.getInstance().createSaleProcessingService();

            mapper.registerModule(new JavaTimeModule());
            mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

        } catch (Exception e) {
            throw new RuntimeException("Failed to init SaleListServlet via Factory", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        Object userIdObj = req.getSession().getAttribute("userId");
        if (userIdObj == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"error\":\"User not authenticated or session expired\"}");
            return;
        }

        try {
            long pharmacistId = (Long) userIdObj;

            var salesList = saleProcessingService.getSalesByPharmacist(pharmacistId);

            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("sales", salesList);

            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write(mapper.writeValueAsString(responseMap));

        } catch (ClassCastException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"Invalid userId format in session\"}");
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}