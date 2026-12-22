package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.PurchaseOrderFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.exception.ValidationException;
import com.lunea.service.PurchaseService;
import com.lunea.service.SupplierService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;

@WebServlet({ "/admin/purchases", "/admin/purchases/*" })
public final class AdminPurchaseController extends BaseController {
    private final PurchaseService purchaseService = new PurchaseService();
    private final SupplierService supplierService = new SupplierService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (action(request)) {
            case "", "/" -> showList(request, response);
            case "/new" -> showNewForm(request, response);
            case "/detail" -> showDetail(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        switch (action(request)) {
            case "/create" -> create(request, response);
            case "/order" -> placeOrder(request, response);
            case "/receive" -> receive(request, response);
            case "/cancel" -> cancel(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/create".equals(action(request))) {
            showNewForm(request, response);
            return;
        }
        showList(request, response);
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return "/admin/purchases";
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("purchases", purchaseService.findAll());
        render(request, response, "admin/purchase-list");
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("suppliers", supplierService.findAll());
        request.setAttribute("variants", purchaseService.findVariantOptions());
        render(request, response, "admin/purchase-form");
    }

    private void showDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = parseIdForAction(request);
        request.setAttribute("purchase", purchaseService.getById(id));
        render(request, response, "admin/purchase-detail");
    }

    private void create(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        PurchaseOrderFormDTO form = PurchaseOrderFormDTO.from(request);
        SessionUserDTO user = (SessionUserDTO) request.getSession(false).getAttribute("user");
        Long id = purchaseService.createDraft(form, user == null ? null : user.getId());
        FlashUtil.success(request, "Đã tạo phiếu nhập nháp");
        response.sendRedirect(request.getContextPath() + "/admin/purchases/detail?id=" + id);
    }

    private void placeOrder(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        long id = parseIdForAction(request);
        purchaseService.placeOrder(id);
        FlashUtil.success(request, "Đã chuyển phiếu nhập sang trạng thái Đã đặt hàng");
        response.sendRedirect(request.getContextPath() + "/admin/purchases/detail?id=" + id);
    }

    private void receive(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        long id = parseIdForAction(request);
        purchaseService.receive(id);
        FlashUtil.success(request, "Đã nhận hàng và cộng tồn kho thành công");
        response.sendRedirect(request.getContextPath() + "/admin/purchases/detail?id=" + id);
    }

    private void cancel(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        long id = parseIdForAction(request);
        purchaseService.cancel(id);
        FlashUtil.success(request, "Đã hủy phiếu nhập hàng");
        response.sendRedirect(request.getContextPath() + "/admin/purchases/detail?id=" + id);
    }

    private static long parseIdForAction(HttpServletRequest request) {
        long id = ParamsUtil.requiredLong(request, "id");
        if (id <= 0) {
            throw new ValidationException(Map.of("id", "Mã phiếu nhập không hợp lệ"));
        }
        return id;
    }

    private static String action(HttpServletRequest request) {
        return Objects.toString(request.getPathInfo(), "");
    }
}
