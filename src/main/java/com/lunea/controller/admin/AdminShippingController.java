package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.ShippingMethodFormDTO;
import com.lunea.exception.ValidationException;
import com.lunea.service.ShippingMethodService;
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

@WebServlet({ "/admin/shipping", "/admin/shipping/*" })
public final class AdminShippingController extends BaseController {
    private final ShippingMethodService shippingMethodService = new ShippingMethodService();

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
            case "/toggle" -> toggle(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String currentAction = action(request);
        if ("/toggle".equals(currentAction) || "/edit".equals(currentAction)) {
            showList(request, response);
            return;
        }
        boolean isEdit = "/update".equals(currentAction);
        if (isEdit) {
            Long id = ParamsUtil.longOrNull(request, "id");
            if (id != null && id > 0) {
                request.setAttribute("shippingMethod", shippingMethodService.getById(id));
            }
        }
        request.setAttribute("isEdit", isEdit);
        request.setAttribute("formAction", isEdit ? "/admin/shipping/update" : "/admin/shipping/create");
        render(request, response, "admin/shipping-form");
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return "/admin/shipping";
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AdminPagination.expose(request, "shippingMethods", shippingMethodService::findPage);
        render(request, response, "admin/shipping-list");
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("isEdit", false);
        request.setAttribute("formAction", "/admin/shipping/create");
        render(request, response, "admin/shipping-form");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = parseIdForAction(request);
        request.setAttribute("shippingMethod", shippingMethodService.getById(id));
        request.setAttribute("isEdit", true);
        request.setAttribute("formAction", "/admin/shipping/update");
        render(request, response, "admin/shipping-form");
    }

    private void create(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        ShippingMethodFormDTO form = ShippingMethodFormDTO.from(request);
        ValidationUtil.check(form);
        shippingMethodService.create(form);
        FlashUtil.success(request, "Thêm phương thức vận chuyển thành công");
        response.sendRedirect(request.getContextPath() + "/admin/shipping");
    }

    private void update(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        ShippingMethodFormDTO form = ShippingMethodFormDTO.from(request);
        if (form.getId() == null || form.getId() <= 0) {
            throw new ValidationException(Map.of("id", "Mã phương thức vận chuyển không hợp lệ"));
        }
        ValidationUtil.check(form);
        shippingMethodService.update(form.getId(), form);
        FlashUtil.success(request, "Cập nhật phương thức vận chuyển thành công");
        response.sendRedirect(request.getContextPath() + "/admin/shipping");
    }

    private void toggle(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        long id = parseIdForAction(request);
        shippingMethodService.toggleActive(id);
        FlashUtil.success(request, "Đã cập nhật trạng thái phương thức vận chuyển");
        response.sendRedirect(request.getContextPath() + "/admin/shipping");
    }

    private static long parseIdForAction(HttpServletRequest request) {
        long id = ParamsUtil.requiredLong(request, "id");
        if (id <= 0) {
            throw new ValidationException(Map.of("id", "Mã phương thức vận chuyển không hợp lệ"));
        }
        return id;
    }

    private static String action(HttpServletRequest request) {
        return Objects.toString(request.getPathInfo(), "");
    }
}
