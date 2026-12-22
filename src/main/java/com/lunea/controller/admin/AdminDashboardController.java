package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.service.DashboardService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/dashboard")
public final class AdminDashboardController extends BaseController {
    private final DashboardService dashboardService = new DashboardService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("dashboard", dashboardService.getSummary());
        request.setAttribute("orderStatuses", EOrderStatus.values());
        render(request, response, "admin/dashboard");
    }
}
