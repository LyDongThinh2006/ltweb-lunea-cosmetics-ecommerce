package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.CouponFormDTO;
import com.lunea.entity.enums.EDiscountType;
import com.lunea.exception.ValidationException;
import com.lunea.service.CouponService;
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

@WebServlet({ "/admin/coupons", "/admin/coupons/*" })
public final class AdminCouponController extends BaseController {
    private final CouponService couponService = new CouponService();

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
                request.setAttribute("coupon", couponService.getById(id));
            }
        }
        request.setAttribute("discountTypes", EDiscountType.values());
        request.setAttribute("isEdit", isEdit);
        request.setAttribute("formAction", isEdit ? "/admin/coupons/update" : "/admin/coupons/create");
        render(request, response, "admin/coupon-form");
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return "/admin/coupons";
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AdminPagination.expose(request, "coupons", couponService::findPage);
        render(request, response, "admin/coupon-list");
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("discountTypes", EDiscountType.values());
        request.setAttribute("isEdit", false);
        request.setAttribute("formAction", "/admin/coupons/create");
        render(request, response, "admin/coupon-form");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = parseIdForAction(request);
        request.setAttribute("coupon", couponService.getById(id));
        request.setAttribute("discountTypes", EDiscountType.values());
        request.setAttribute("isEdit", true);
        request.setAttribute("formAction", "/admin/coupons/update");
        render(request, response, "admin/coupon-form");
    }

    private void create(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        CouponFormDTO form = CouponFormDTO.from(request);
        ValidationUtil.check(form);
        couponService.create(form);
        FlashUtil.success(request, "Thêm mã giảm giá thành công");
        response.sendRedirect(request.getContextPath() + "/admin/coupons");
    }

    private void update(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        CouponFormDTO form = CouponFormDTO.from(request);
        if (form.getId() == null || form.getId() <= 0) {
            throw new ValidationException(Map.of("id", "Mã giảm giá không hợp lệ"));
        }
        ValidationUtil.check(form);
        couponService.update(form.getId(), form);
        FlashUtil.success(request, "Cập nhật mã giảm giá thành công");
        response.sendRedirect(request.getContextPath() + "/admin/coupons");
    }

    private void toggle(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        long id = parseIdForAction(request);
        couponService.toggleActive(id);
        FlashUtil.success(request, "Đã cập nhật trạng thái mã giảm giá");
        response.sendRedirect(request.getContextPath() + "/admin/coupons");
    }

    private static long parseIdForAction(HttpServletRequest request) {
        long id = ParamsUtil.requiredLong(request, "id");
        if (id <= 0) {
            throw new ValidationException(Map.of("id", "Mã giảm giá không hợp lệ"));
        }
        return id;
    }

    private static String action(HttpServletRequest request) {
        return Objects.toString(request.getPathInfo(), "");
    }
}
