package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.EmployeeDTO;
import com.lunea.dto.EmployeeFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.entity.RoleEntity;
import com.lunea.entity.enums.EUserStatus;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.service.AuthService;
import com.lunea.service.EmployeeService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.SessionUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@WebServlet({"/admin/employees", "/admin/employees/*"})
public class AdminEmployeeController extends BaseController {
    private static final String BASE_PATH = "/admin/employees";

    private final AuthService authService = new AuthService();
    private final EmployeeService employeeService = new EmployeeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        if (requireAdmin(req, resp) == null) {
            return;
        }
        String action = Objects.toString(req.getPathInfo(), "");
        switch (action) {
            case "" -> showList(req, resp);
            case "/new" -> showNewForm(req, resp);
            case "/edit" -> showEditForm(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws IOException {
        if (requireAdmin(req, resp) == null) {
            return;
        }
        String action = Objects.toString(req.getPathInfo(), "");
        switch (action) {
            case "/create" -> create(req, resp);
            case "/update" -> update(req, resp);
            case "/lock" -> toggleStatus(req, resp, EUserStatus.LOCKED, "Đã khóa tài khoản nhân viên");
            case "/unlock" -> toggleStatus(req, resp, EUserStatus.ACTIVE, "Đã mở khóa tài khoản nhân viên");
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void showForm(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        String action = Objects.toString(req.getPathInfo(), "");
        if (!"/create".equals(action) && !"/update".equals(action)) {
            super.showForm(req, resp);
            return;
        }
        if ("/update".equals(action)) {
            Long id = safeLongParam(req, "id");
            if (id == null) {
                super.showForm(req, resp);
                return;
            }
            try {
                req.setAttribute("employee", employeeService.getEmployee(id));
            } catch (NotFoundException ignored) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }
        req.setAttribute("activeAdminTab", "employees");
        req.setAttribute("roles", employeeService.listRoles());
        render(req, resp, "admin/employee-form");
    }

    @Override
    protected String fallbackPath(HttpServletRequest req) {
        return BASE_PATH;
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        req.setAttribute("activeAdminTab", "employees");
        req.setAttribute("employees", employeeService.listEmployees());
        render(req, resp, "admin/employee-list");
    }

    private void showNewForm(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        req.setAttribute("activeAdminTab", "employees");
        req.setAttribute("roles", employeeService.listRoles());
        render(req, resp, "admin/employee-form");
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        Long id = ParamsUtil.requiredLong(req, "id");
        EmployeeDTO employee = employeeService.getEmployee(id);
        req.setAttribute("activeAdminTab", "employees");
        req.setAttribute("employee", employee);
        req.setAttribute("roles", employeeService.listRoles());
        render(req, resp, "admin/employee-form");
    }

    private void create(HttpServletRequest req, HttpServletResponse resp)
        throws IOException {
        EmployeeFormDTO form = EmployeeFormDTO.from(req);
        ValidationUtil.check(form);
        employeeService.createEmployee(form);
        FlashUtil.success(req, "Thêm nhân viên thành công");
        resp.sendRedirect(req.getContextPath() + BASE_PATH);
    }

    private void update(HttpServletRequest req, HttpServletResponse resp)
        throws IOException {
        Long id = ParamsUtil.requiredLong(req, "id");
        EmployeeFormDTO form = EmployeeFormDTO.from(req);
        ValidationUtil.check(form);
        employeeService.updateEmployee(id, form);
        FlashUtil.success(req, "Cập nhật nhân viên thành công");
        resp.sendRedirect(req.getContextPath() + BASE_PATH);
    }

    private void toggleStatus(HttpServletRequest req, HttpServletResponse resp,
                              EUserStatus nextStatus, String successMessage)
        throws IOException {
        Long id = ParamsUtil.requiredLong(req, "id");
        employeeService.toggleEmployeeStatus(id, nextStatus);
        FlashUtil.success(req, successMessage);
        resp.sendRedirect(req.getContextPath() + BASE_PATH);
    }

    private SessionUserDTO requireAdmin(HttpServletRequest req, HttpServletResponse resp)
        throws IOException {
        HttpSession session = req.getSession(false);
        SessionUserDTO user = session == null ? null : (SessionUserDTO) session.getAttribute(SessionUtil.USER_ATTR);
        if (user != null) {
            user = authService.reload(user.getId()).orElse(null);
            if (user == null) {
                session.invalidate();
            } else {
                session.setAttribute(SessionUtil.USER_ATTR, user);
            }
        }
        if (user == null) {
            String back = URLEncoder.encode(BASE_PATH, StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/auth/login?returnUrl=" + back);
            return null;
        }
        if (user.isCustomer() || !RoleEntity.ADMIN.equals(user.getRole())) {
            throw new ForbiddenException();
        }
        resp.setHeader("Cache-Control", "no-store");
        return user;
    }

    private Long safeLongParam(HttpServletRequest req, String name) {
        String raw = ParamsUtil.trimmed(req, name);
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(raw);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
