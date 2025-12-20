package org.example.controller.manager;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.example.dto.SalesStatsWithSales;
import org.example.entity.User;
import org.example.service.ISalesStatisticsService;
import org.example.factory.ConcreteServiceFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@WebServlet("/api/auth/sale/stats")
public class SalesStatisticsServlet extends HttpServlet {
    private ISalesStatisticsService statisticsService;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void init() {
        try {
            this.statisticsService = ConcreteServiceFactory.getInstance().createSalesStatisticsService();

            mapper.registerModule(new JavaTimeModule());
            mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

        } catch (Exception e) {
            throw new RuntimeException("Failed to init SalesStatisticsServlet via Factory", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String mode = req.getParameter("statsMode");
        Long pharmacyId;
        Object userObj = req.getSession().getAttribute("user");

        if (userObj instanceof User user) {
            pharmacyId = user.getPharmacyId();
        } else {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"error\":\"User session is required.\"}");
            return;
        }

        if (pharmacyId == null) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            resp.getWriter().write("{\"error\":\"Manager/Pharmacist is not linked to a pharmacy.\" }");
            return;
        }

        if (mode == null || mode.isBlank()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Parameter 'statsMode' is required\"}");
            return;
        }

        try {
            SalesStatsWithSales stats;
            switch (mode) {
                case "day" -> {
                    String dateStr = req.getParameter("date");
                    validateParam(dateStr, "date");
                    LocalDate date = LocalDate.parse(dateStr);
                    stats = statisticsService.getDailyStats(date, pharmacyId);
                    resp.getWriter().write(mapper.writeValueAsString(stats));
                }
                case "week" -> {
                    String dateStr = req.getParameter("date");
                    validateParam(dateStr, "date");
                    LocalDate date = LocalDate.parse(dateStr);
                    stats = statisticsService.getWeeklyStats(date, pharmacyId);
                    resp.getWriter().write(mapper.writeValueAsString(stats));
                }
                case "month" -> {
                    int year = Integer.parseInt(req.getParameter("year"));
                    int month = Integer.parseInt(req.getParameter("month"));
                    stats = statisticsService.getMonthlyStats(year, month, pharmacyId);
                    resp.getWriter().write(mapper.writeValueAsString(stats));
                }
                case "period" -> {
                    LocalDateTime from = LocalDateTime.parse(req.getParameter("from"));
                    LocalDateTime to = LocalDateTime.parse(req.getParameter("to"));
                    stats = statisticsService.getPeriodStats(from, to, pharmacyId);
                    resp.getWriter().write(mapper.writeValueAsString(stats));
                }
                default -> {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().write("{\"error\":\"Invalid mode\"}");
                }
            }
        } catch (DateTimeParseException | NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Invalid parameter format: " + e.getMessage() + "\"}");
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"Internal server error\"}");
        }
    }

    private void validateParam(String param, String name) throws IOException {
        if (param == null || param.isBlank()) {
            throw new IllegalArgumentException("Parameter " + name + " is required");
        }
    }
}