package com.lunea.controller.client;

import com.lunea.controller.BaseController;
import com.lunea.dto.SessionUserDTO;
import com.lunea.exception.ForbiddenException;
import com.lunea.service.WishlistService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.SafeRedirect;
import com.lunea.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@WebServlet({"/account/wishlist", "/account/wishlist/*"})
public class WishlistController extends BaseController {
    private static final String BASE_PATH = "/account/wishlist";

    private final WishlistService wishlistService = new WishlistService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        SessionUserDTO user = requireCustomer(req, resp);
        if (user == null) {
            return;
        }
        String action = Objects.toString(req.getPathInfo(), "");
        if (action.isEmpty() || "/".equals(action)) {
            showList(req, resp, user.getId());
            return;
        }
        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SessionUserDTO user = requireCustomer(req, resp);
        if (user == null) {
            return;
        }
        String action = Objects.toString(req.getPathInfo(), "");
        switch (action) {
            case "/add" -> add(req, resp, user.getId());
            case "/remove" -> remove(req, resp, user.getId());
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected String fallbackPath(HttpServletRequest req) {
        return BASE_PATH;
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
        String returnUrl = ParamsUtil.trimmed(req, "returnUrl");
        if (returnUrl.isEmpty()) {
            return req.getContextPath() + BASE_PATH;
        }
        return SafeRedirect.resolve(req, returnUrl);
    }

    // Kiểm tra người dùng đã đăng nhập với vai trò khách hàng chưa (chưa đăng nhập -> login, sai vai trò -> 403)
    private SessionUserDTO requireCustomer(HttpServletRequest req, HttpServletResponse resp)
        throws IOException {
        SessionUserDTO user = SessionUtil.currentUser(req);
        if (user == null) {
            String back = URLEncoder.encode(BASE_PATH, StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/auth/login?returnUrl=" + back);
            return null;
        }
        if (!user.isCustomer()) {
            throw new ForbiddenException();
        }
        return user;
    }
}
