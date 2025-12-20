package org.example.controller.customer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.example.service.IMedicineService;
import org.example.factory.ConcreteServiceFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/auth/medicine/search")
public class MedicineSearchServlet extends HttpServlet {
    private IMedicineService medicineService;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void init() {
        try {
            this.medicineService = ConcreteServiceFactory.getInstance().createMedicineService();

            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        } catch (Exception e) {
            throw new RuntimeException("Failed to init MedicineSearchServlet via Factory", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String text = req.getParameter("text");
        if (text != null) {
            var data = medicineService.searchWithPrices(text);

            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write(mapper.writeValueAsString(data));
            return;
        }

        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        resp.getWriter().write("{\"error\":\"Provide a non-empty ?text=... parameter\"}");
    }
}