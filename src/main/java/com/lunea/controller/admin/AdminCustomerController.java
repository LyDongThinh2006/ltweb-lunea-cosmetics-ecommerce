package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.entity.RoleEntity;
import com.lunea.entity.enums.EUserStatus;
import com.lunea.service.EmployeeService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

@WebServlet({"/admin/customers", "/admin/customers/*"})
public class AdminCustomerController extends BaseController {
    private static final String BASE_PATH = "/admin/customers";

    private final EmployeeService employeeService = new EmployeeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        requireEmployeeRole(req, RoleEntity.ADMIN);
        String action = Objects.toString(req.getPathInfo(), "");
        if (!action.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("activeAdminTab", "customers");
        req.setAttribute("customers", employeeService.listCustomers());
        render(req, resp, "admin/customer-list");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        requireEmployeeRole(req, RoleEntity.ADMIN);
        String action = Objects.toString(req.getPathInfo(), "");
        switch (action) {
            case "/lock" -> toggleStatus(req, resp, EUserStatus.LOCKED, "Đã khóa tài khoản khách hàng");
            case "/unlock" -> toggleStatus(req, resp, EUserStatus.ACTIVE, "Đã mở khóa tài khoản khách hàng");
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected String fallbackPath(HttpServletRequest req) {
        return BASE_PATH;
    }

    private void toggleStatus(HttpServletRequest req, HttpServletResponse resp,
                              EUserStatus nextStatus, String successMessage) throws IOException {
        Long id = ParamsUtil.requiredLong(req, "id");
        employeeService.toggleCustomerStatus(id, nextStatus);
        FlashUtil.success(req, successMessage);
        resp.sendRedirect(req.getContextPath() + BASE_PATH);
    }
}
