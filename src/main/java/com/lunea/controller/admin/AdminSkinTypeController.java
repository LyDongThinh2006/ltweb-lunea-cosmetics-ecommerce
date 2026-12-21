package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.SkinTypeFormDTO;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ValidationException;
import com.lunea.service.SkinTypeService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

@WebServlet({"/admin/skin-types", "/admin/skin-types/*"})
public final class AdminSkinTypeController extends BaseController {
    private final SkinTypeService skinTypeService = new SkinTypeService();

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
        request.setAttribute("isEdit", isEdit);
        request.setAttribute("formAction", isEdit ? "/admin/skin-types/update" : "/admin/skin-types/create");
        render(request, response, "admin/skin-type-form");
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return "/admin/skin-types";
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("skinTypes", skinTypeService.findAll());
        render(request, response, "admin/skin-type-list");
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("isEdit", false);
        request.setAttribute("formAction", "/admin/skin-types/create");
        render(request, response, "admin/skin-type-form");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = parseIdForAction(request);
        request.setAttribute("skinType", skinTypeService.getById(id));
        request.setAttribute("isEdit", true);
        request.setAttribute("formAction", "/admin/skin-types/update");
        render(request, response, "admin/skin-type-form");
    }

    private void create(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        SkinTypeFormDTO form = SkinTypeFormDTO.from(request);
        ValidationUtil.check(form);
        skinTypeService.create(form);
        FlashUtil.success(request, "Thêm loại da thành công");
        response.sendRedirect(request.getContextPath() + "/admin/skin-types");
    }

    private void update(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        SkinTypeFormDTO form = SkinTypeFormDTO.from(request);
        if (form.id() == null) {
            throw new BusinessException("Thiếu mã loại da cần cập nhật");
        }
        ValidationUtil.check(form);
        skinTypeService.update(form.id(), form);
        FlashUtil.success(request, "Cập nhật loại da thành công");
        response.sendRedirect(request.getContextPath() + "/admin/skin-types");
    }

    private void delete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Long id = parseIdForAction(request);
        skinTypeService.delete(id);
        FlashUtil.success(request, "Xóa loại da thành công");
        response.sendRedirect(request.getContextPath() + "/admin/skin-types");
    }

    private static Long parseIdForAction(HttpServletRequest request) {
        try {
            return ParamsUtil.requiredLong(request, "id");
        } catch (ValidationException failure) {
            throw new BusinessException("Mã loại da không hợp lệ");
        }
    }

    private static String action(HttpServletRequest request) {
        return Objects.toString(request.getPathInfo(), "");
    }
}
