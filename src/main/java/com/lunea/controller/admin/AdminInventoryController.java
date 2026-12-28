package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.InventoryAdjustFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.service.InventoryService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

@WebServlet({ "/admin/inventory", "/admin/inventory/*" })
public final class AdminInventoryController extends BaseController {
    private final InventoryService inventoryService = new InventoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (action(request)) {
            case "", "/" -> showList(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        switch (action(request)) {
            case "/adjust" -> adjust(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showList(request, response);
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        int page = AdminPagination.pageNumber(request);
        String path = "/admin/inventory?page=" + page;
        return "true".equalsIgnoreCase(request.getParameter("lowStock")) ? path + "&lowStock=true" : path;
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean lowStockOnly = "true".equalsIgnoreCase(request.getParameter("lowStock"));
        request.setAttribute("lowStockOnly", lowStockOnly);
        AdminPagination.expose(request, "inventories", (offset, limit) ->
                inventoryService.findPage(lowStockOnly, offset, limit));
        render(request, response, "admin/inventory-list");
    }

    private void adjust(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        InventoryAdjustFormDTO form = InventoryAdjustFormDTO.from(request);
        ValidationUtil.check(form);
        SessionUserDTO user = (SessionUserDTO) request.getSession(false).getAttribute("user");
        inventoryService.adjust(form, user == null ? null : user.getId());
        FlashUtil.success(request, "Cập nhật tồn kho thành công");
        response.sendRedirect(request.getContextPath() + fallbackPath(request));
    }

    private static String action(HttpServletRequest request) {
        return Objects.toString(request.getPathInfo(), "");
    }
}
