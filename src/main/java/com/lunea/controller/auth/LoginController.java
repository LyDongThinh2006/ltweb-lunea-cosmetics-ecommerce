package com.lunea.controller.auth;

import com.lunea.controller.BaseController;
import com.lunea.dto.LoginFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.exception.BusinessException;
import com.lunea.filter.Permissions;
import com.lunea.service.AuthService;
import com.lunea.service.CartService;
import com.lunea.util.CheckoutTokens;
import com.lunea.util.CsrfUtil;
import com.lunea.util.FlashUtil;
import com.lunea.util.GuestCartUtil;
import com.lunea.util.SafeRedirect;
import com.lunea.util.SessionUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/auth/login")
public class LoginController extends BaseController {
    private static final Logger LOG = LoggerFactory.getLogger(LoginController.class);
    private final AuthService authService = new AuthService();
    private final CartService cartService = new CartService();

    // Mở trang đăng nhập; nếu đã đăng nhập thì chuyển thẳng về trang mặc định theo vai trò
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        SessionUserDTO user = currentUser(request);
        if (user != null) {
            response.sendRedirect(request.getContextPath() + defaultLandingPath(user));
            return;
        }
        showForm(request, response);
    }

    // Xử lý đăng nhập: xác thực, gộp giỏ tạm (nếu là khách), nâng cấp phiên an toàn và chuyển hướng trang đích
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        LoginFormDTO form = LoginFormDTO.from(request);
        ValidationUtil.check(form);

        HttpSession session = request.getSession();
        SessionUserDTO user;
        try {
            user = authService.authenticate(form.getEmail(), form.getPassword());
        } catch (BusinessException failure) {
            // Giữ lại returnUrl qua PRG để nhập lại đúng mật khẩu không mất trang đích
            rememberRetryReturnUrl(request, form.getReturnUrl());
            throw failure;
        }

        // Khóa trên guestCart (chung khóa với GuestCartUtil) để tránh mất hàng khi 2 tab vừa thêm giỏ vừa login
        var guestCart = GuestCartUtil.getOrCreate(session);
        synchronized (guestCart) {
            // Kiểm tra lại để chặn bấm đúp nút đăng nhập chạy gộp giỏ / xoay session 2 lần
            if (currentUser(request) == null) {
                if (user.isCustomer()) {
                    try {
                        cartService.merge(user.getId(), guestCart);
                    } catch (RuntimeException failure) {
                        LOG.warn("Không thể gộp giỏ khi đăng nhập", failure);
                        rememberRetryReturnUrl(request, form.getReturnUrl());
                        throw new BusinessException("Chưa thể gộp giỏ hàng. Giỏ tạm vẫn được giữ, vui lòng thử lại.",
                                failure);
                    }
                }
                // Đổi session ID (chống Session Fixation), xóa checkout token cũ và xoay CSRF token mới
                request.changeSessionId();
                CheckoutTokens.clear(session);
                session.setAttribute(SessionUtil.CSRF_ATTR, CsrfUtil.newToken());
                // Chỉ đánh dấu đã đăng nhập sau khi gộp giỏ thành công
                session.setAttribute(SessionUtil.USER_ATTR, user);
                FlashUtil.success(request, "Đăng nhập thành công");
            }
        }

        // Lấy user thực tế trong session phòng trường hợp request thứ 2 bỏ qua khối if ở trên
        SessionUserDTO activeUser = currentUser(request);
        String target = resolvePostLoginPath(activeUser != null ? activeUser : user, form.getReturnUrl());
        response.sendRedirect(SafeRedirect.resolve(request, target));
    }

    // Lọc an toàn returnUrl rồi nạp dữ liệu hiển thị form auth/login.jsp
    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        String rawReturnUrl = request.getParameter("returnUrl");
        request.setAttribute("returnUrl",
            rawReturnUrl == null || rawReturnUrl.isBlank() ? "" : SafeRedirect.resolve("", rawReturnUrl));
        render(request, response, "auth/login");
    }

    // Xác định URL quay lại khi gặp BusinessException (PRG), giữ kèm ?returnUrl=... nếu khác /home
    @Override
    protected String fallbackPath(HttpServletRequest req) {
        if (req.getAttribute("retryReturnUrl") instanceof String returnUrl && !"/home".equals(returnUrl)) {
            return "/auth/login?returnUrl=" + URLEncoder.encode(returnUrl, StandardCharsets.UTF_8);
        }
        return "/auth/login";
    }

    // Chọn trang đích sau đăng nhập dựa trên returnUrl và quyền truy cập; không hợp lệ thì về trang mặc định
    static String resolvePostLoginPath(SessionUserDTO user, String rawReturnUrl) {
        String defaultPath = defaultLandingPath(user);
        if (rawReturnUrl == null || rawReturnUrl.isBlank()) {
            return defaultPath;
        }
        String resolved = SafeRedirect.resolve("", rawReturnUrl);
        String path = extractPath(resolved);
        if ("/home".equals(path) || "/auth".equals(path) || path.startsWith("/auth/")) {
            return defaultPath;
        }
        if (isProtectedPath(path) && !Permissions.allows(user.isCustomer(), user.getRole(), path)) {
            return defaultPath;
        }
        return resolved;
    }

    // Lưu tạm returnUrl đã lọc an toàn vào request để fallbackPath gắn lại vào query khi login lỗi
    private static void rememberRetryReturnUrl(HttpServletRequest request, String rawReturnUrl) {
        if (rawReturnUrl != null && !rawReturnUrl.isBlank()) {
            request.setAttribute("retryReturnUrl", SafeRedirect.resolve("", rawReturnUrl));
        }
    }

    // Trả về trang mặc định theo vai trò: khách hàng -> /home, nhân viên -> /admin/dashboard
    private static String defaultLandingPath(SessionUserDTO user) {
        return user.isCustomer() ? "/home" : "/admin/dashboard";
    }

    // Cắt bỏ phần ?query phía sau để lấy đường dẫn thuần phục vụ kiểm tra quyền
    private static String extractPath(String relativeUrl) {
        int queryIndex = relativeUrl.indexOf('?');
        return queryIndex >= 0 ? relativeUrl.substring(0, queryIndex) : relativeUrl;
    }

    // Kiểm tra đường dẫn có thuộc khu vực cần phân quyền (/account/* hoặc /admin/*) hay không
    private static boolean isProtectedPath(String path) {
        return "/account".equals(path) || path.startsWith("/account/")
            || "/admin".equals(path) || path.startsWith("/admin/");
    }
}
