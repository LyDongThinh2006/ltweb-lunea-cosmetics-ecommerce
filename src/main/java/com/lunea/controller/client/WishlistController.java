package com.lunea.controller.client;

import com.lunea.controller.BaseController;
import com.lunea.dto.SessionUserDTO;
import com.lunea.service.WishlistService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.SafeRedirect;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

@WebServlet({"/account/wishlist", "/account/wishlist/*"})
public class WishlistController extends BaseController {
    private static final String BASE_PATH = "/account/wishlist";

    private final WishlistService wishlistService = new WishlistService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        SessionUserDTO user = requireCustomer(req);
        String action = Objects.toString(req.getPathInfo(), "");
        if (action.isEmpty() || "/".equals(action)) {
            showList(req, resp, user.getId());
            return;
        }
        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SessionUserDTO user = requireCustomer(req);
        String action = Objects.toString(req.getPathInfo(), "");
        switch (action) {
            case "/add" -> add(req, resp, user.getId());
            case "/remove" -> remove(req, resp, user.getId());
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected String fallbackPath(HttpServletRequest req) {
        String returnUrl = ParamsUtil.trimmed(req, "returnUrl");
        return returnUrl.isEmpty() ? BASE_PATH : returnUrl;
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp, Long customerId)
        throws ServletException, IOException {
        req.setAttribute("activeTab", "wishlist");
        req.setAttribute("items", wishlistService.list(customerId));
        render(req, resp, "client/wishlist");
    }

    private void add(HttpServletRequest req, HttpServletResponse resp, Long customerId)
        throws IOException {
        Long productId = ParamsUtil.requiredLong(req, "productId");
        wishlistService.add(customerId, productId);
        FlashUtil.success(req, "Đã thêm sản phẩm vào danh sách yêu thích");
        resp.sendRedirect(resolveTarget(req));
    }

    private void remove(HttpServletRequest req, HttpServletResponse resp, Long customerId)
        throws IOException {
        Long productId = ParamsUtil.requiredLong(req, "productId");
        wishlistService.remove(customerId, productId);
        FlashUtil.success(req, "Đã bỏ sản phẩm khỏi danh sách yêu thích");
        resp.sendRedirect(resolveTarget(req));
    }

    private String resolveTarget(HttpServletRequest req) {
        return SafeRedirect.resolve(req, fallbackPath(req));
    }
}
