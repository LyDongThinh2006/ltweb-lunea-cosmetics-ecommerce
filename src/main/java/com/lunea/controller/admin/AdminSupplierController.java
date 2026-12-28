package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.SupplierFormDTO;
import com.lunea.exception.ValidationException;
import com.lunea.service.SupplierService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;

@WebServlet({ "/admin/suppliers", "/admin/suppliers/*" })
public final class AdminSupplierController extends BaseController {
    private final SupplierService supplierService = new SupplierService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (action(request)) {
            case "", "/" -> showList(request, response);
            case "/new" -> showNewForm(request, response);
            case "/edit" -> showEditForm(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        switch (action(request)) {
            case "/create" -> create(request, response);
            case "/update" -> update(request, response);
            case "/delete" -> delete(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String currentAction = action(request);
        if ("/delete".equals(currentAction) || "/edit".equals(currentAction)) {
            showList(request, response);
            return;
        }
        boolean isEdit = "/update".equals(currentAction);
        request.setAttribute("isEdit", isEdit);
        request.setAttribute("formAction", isEdit ? "/admin/suppliers/update" : "/admin/suppliers/create");
        render(request, response, "admin/supplier-form");
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return "/admin/suppliers";
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AdminPagination.expose(request, "suppliers", supplierService::findPage);
        render(request, response, "admin/supplier-list");
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("isEdit", false);
        request.setAttribute("formAction", "/admin/suppliers/create");
        render(request, response, "admin/supplier-form");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = parseIdForAction(request);
        request.setAttribute("supplier", supplierService.getById(id));
        request.setAttribute("isEdit", true);
        request.setAttribute("formAction", "/admin/suppliers/update");
        render(request, response, "admin/supplier-form");
    }

    private void create(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        SupplierFormDTO form = SupplierFormDTO.from(request);
        ValidationUtil.check(form);
        supplierService.create(form);
        FlashUtil.success(request, "Thêm nhà cung cấp thành công");
        response.sendRedirect(request.getContextPath() + "/admin/suppliers");
    }

    private void update(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        SupplierFormDTO form = SupplierFormDTO.from(request);
        if (form.getId() == null || form.getId() <= 0) {
            throw new ValidationException(Map.of("id", "Mã nhà cung cấp không hợp lệ"));
        }
        ValidationUtil.check(form);
        supplierService.update(form.getId(), form);
        FlashUtil.success(request, "Cập nhật nhà cung cấp thành công");
        response.sendRedirect(request.getContextPath() + "/admin/suppliers");
    }

    private void delete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        long id = parseIdForAction(request);
        supplierService.delete(id);
        FlashUtil.success(request, "Xóa nhà cung cấp thành công");
        response.sendRedirect(request.getContextPath() + "/admin/suppliers");
    }

    private static long parseIdForAction(HttpServletRequest request) {
        long id = ParamsUtil.requiredLong(request, "id");
        if (id <= 0) {
            throw new ValidationException(Map.of("id", "Mã nhà cung cấp không hợp lệ"));
        }
        return id;
    }

    private static String action(HttpServletRequest request) {
        return Objects.toString(request.getPathInfo(), "");
    }
}
