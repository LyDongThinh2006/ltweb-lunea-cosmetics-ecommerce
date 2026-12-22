package com.lunea.controller.client;

import com.lunea.controller.BaseController;
import com.lunea.dto.CartDTO;
import com.lunea.dto.CartItemFormDTO;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.ValidationException;
import com.lunea.service.CartService;
import com.lunea.util.FlashUtil;
import com.lunea.util.GuestCartUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.SafeRedirect;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

@WebServlet({"/cart", "/cart/*"})
public final class CartController extends BaseController {
    private static final Set<String> ACTIONS = Set.of("/add", "/update", "/remove");
    private final CartService cartService = new CartService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        if (path == null) {
            showForm(request, response);
        } else if (ACTIONS.contains(path)) {
            response.setHeader("Allow", "POST");
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = request.getPathInfo();
        if (action == null) {
            response.setHeader("Allow", "GET, HEAD");
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        if (!ACTIONS.contains(action)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        var guest = GuestCartUtil.getOrCreate(request.getSession());
        // Dùng cùng khóa với login để request đến trong lúc gộp chọn đúng giỏ.
        synchronized (guest) {
            Long customerId = customerId(request);
            Long variantId = ParamsUtil.longOrNull(request, "variantId");
            if (variantId == null || variantId <= 0) {
                throw new ValidationException(Map.of("variantId", "Biến thể không hợp lệ"));
            }

            switch (action) {
                case "/remove" -> {
                    if (customerId == null) cartService.removeGuestItem(guest, variantId);
                    else cartService.removeCustomerItem(customerId, variantId);
                    FlashUtil.success(request, "Đã xóa sản phẩm khỏi giỏ hàng");
                }
                case "/add" -> {
                    int quantity = validQuantity(request, variantId);
                    String productSlug = request.getParameter("productSlug");
                    if (customerId == null) cartService.addGuestItem(guest, variantId, quantity, productSlug);
                    else cartService.addCustomerItem(customerId, variantId, quantity, productSlug);
                    FlashUtil.success(request, "Đã thêm sản phẩm vào giỏ hàng");
                }
                case "/update" -> {
                    request.setAttribute("editedVariantId", variantId);
                    request.setAttribute("editedQuantity", ParamsUtil.trimmed(request, "quantity"));
                    int quantity = validQuantity(request, variantId);
                    if (customerId == null) cartService.updateGuestItem(guest, variantId, quantity);
                    else cartService.updateCustomerItem(customerId, variantId, quantity);
                    FlashUtil.success(request, "Đã cập nhật số lượng");
                }
                default -> throw new IllegalStateException("Hành động giỏ hàng không hợp lệ");
            }
        }
        response.sendRedirect(SafeRedirect.resolve(request, fallbackPath(request)));
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        var guest = GuestCartUtil.getOrCreate(request.getSession());
        CartDTO cart;
        Long customerId;
        try {
            synchronized (guest) {
                customerId = customerId(request);
                cart = customerId == null ? cartService.viewGuestCart(guest) : cartService.viewCustomerCart(customerId);
            }
        } catch (ForbiddenException failure) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (request.getAttribute("editedVariantId") instanceof Long variantId
                && cart.getLines().stream().noneMatch(line -> line.getVariantId() == variantId)) {
            request.removeAttribute("editedVariantId");
        }
        request.setAttribute("cart", cart);
        request.setAttribute("guestCartView", customerId == null);
        response.setHeader("Cache-Control", "no-store");
        render(request, response, "client/cart");
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return "/cart";
    }

    private Long customerId(HttpServletRequest request) {
        var user = currentUser(request);
        if (user == null) {
            return null;
        }
        if (!user.isCustomer()) {
            throw new ForbiddenException();
        }
        return user.getId();
    }

    private int validQuantity(HttpServletRequest request, long variantId) {
        CartItemFormDTO form = new CartItemFormDTO(variantId, ParamsUtil.intOrNull(request, "quantity"));
        ValidationUtil.check(form);
        return form.getQuantity();
    }
}
