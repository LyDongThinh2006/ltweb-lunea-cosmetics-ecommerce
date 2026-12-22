package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.BrandFormDTO;
import com.lunea.exception.ValidationException;
import com.lunea.service.BrandService;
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

@WebServlet({ "/admin/brands", "/admin/brands/*" })
public final class AdminBrandController extends BaseController {
    private final BrandService brandService = new BrandService();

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
        request.setAttribute("formAction", isEdit ? "/admin/brands/update" : "/admin/brands/create");
        render(request, response, "admin/brand-form");
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return "/admin/brands";
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("brands", brandService.findAll());
        render(request, response, "admin/brand-list");
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("isEdit", false);
        request.setAttribute("formAction", "/admin/brands/create");
        render(request, response, "admin/brand-form");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = parseIdForAction(request);
        request.setAttribute("brand", brandService.getById(id));
        request.setAttribute("isEdit", true);
        request.setAttribute("formAction", "/admin/brands/update");
        render(request, response, "admin/brand-form");
    }

    private void create(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        BrandFormDTO form = BrandFormDTO.from(request);
        ValidationUtil.check(form);
        brandService.create(form);
        FlashUtil.success(request, "Thêm thương hiệu thành công");
        response.sendRedirect(request.getContextPath() + "/admin/brands");
    }

    private void update(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        BrandFormDTO form = BrandFormDTO.from(request);
        if (form.getId() == null || form.getId() <= 0) {
            throw new ValidationException(Map.of("id", "Mã thương hiệu không hợp lệ"));
        }
        ValidationUtil.check(form);
        brandService.update(form.getId(), form);
        FlashUtil.success(request, "Cập nhật thương hiệu thành công");
        response.sendRedirect(request.getContextPath() + "/admin/brands");
    }

    private void delete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Long id = parseIdForAction(request);
        brandService.delete(id);
        FlashUtil.success(request, "Xóa thương hiệu thành công");
        response.sendRedirect(request.getContextPath() + "/admin/brands");
    }

    private static Long parseIdForAction(HttpServletRequest request) {
        long id = ParamsUtil.requiredLong(request, "id");
        if (id <= 0) {
            throw new ValidationException(Map.of("id", "Mã thương hiệu không hợp lệ"));
        }
        return id;
    }

    private static String action(HttpServletRequest request) {
        return Objects.toString(request.getPathInfo(), "");
    }
}
