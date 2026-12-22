package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.CategoryFormDTO;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ValidationException;
import com.lunea.service.CategoryService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

@WebServlet({"/admin/categories", "/admin/categories/*"})
public final class AdminCategoryController extends BaseController {
    private final CategoryService categoryService = new CategoryService();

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
        boolean isEdit = "/update".equals(action(request));
        request.setAttribute("parentOptions", categoryService.findAll());
        request.setAttribute("isEdit", isEdit);
        request.setAttribute("formAction", isEdit ? "/admin/categories/update" : "/admin/categories/create");
        render(request, response, "admin/category-form");
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return "/admin/categories";
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("categories", categoryService.findAll());
        render(request, response, "admin/category-list");
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("parentOptions", categoryService.findAll());
        request.setAttribute("isEdit", false);
        request.setAttribute("formAction", "/admin/categories/create");
        render(request, response, "admin/category-form");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = parseIdForAction(request);
        request.setAttribute("category", categoryService.getById(id));
        request.setAttribute("parentOptions", categoryService.findAll());
        request.setAttribute("isEdit", true);
        request.setAttribute("formAction", "/admin/categories/update");
        render(request, response, "admin/category-form");
    }

    private void create(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        CategoryFormDTO form = CategoryFormDTO.from(request);
        ValidationUtil.check(form);
        categoryService.create(form);
        FlashUtil.success(request, "Thêm danh mục thành công");
        response.sendRedirect(request.getContextPath() + "/admin/categories");
    }

    private void update(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        CategoryFormDTO form = CategoryFormDTO.from(request);
        if (form.id() == null) {
            throw new BusinessException("Thiếu mã danh mục cần cập nhật");
        }
        ValidationUtil.check(form);
        categoryService.update(form.id(), form);
        FlashUtil.success(request, "Cập nhật danh mục thành công");
        response.sendRedirect(request.getContextPath() + "/admin/categories");
    }

    private void delete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Long id = parseIdForAction(request);
        categoryService.delete(id);
        FlashUtil.success(request, "Xóa danh mục thành công");
        response.sendRedirect(request.getContextPath() + "/admin/categories");
    }

    private static Long parseIdForAction(HttpServletRequest request) {
        try {
            return ParamsUtil.requiredLong(request, "id");
        } catch (ValidationException failure) {
            throw new BusinessException("Mã danh mục không hợp lệ");
        }
    }

    private static String action(HttpServletRequest request) {
        return Objects.toString(request.getPathInfo(), "");
    }
}
