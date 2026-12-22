package com.lunea.filter;

import com.lunea.dao.CartDAO;
import com.lunea.dto.CartDTO;
import com.lunea.dto.CheckoutDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.util.GuestCartUtil;
import com.lunea.util.SessionUtil;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(urlPatterns = "/WEB-INF/views/*", dispatcherTypes = DispatcherType.FORWARD)
public final class CartBadgeFilter implements Filter {
    private final CartDAO carts = new CartDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest http = (HttpServletRequest) request;
        HttpSession session = http.getSession(false);
        SessionUserDTO user = SessionUtil.currentUser(http);
        if (session != null && (user == null || user.isCustomer())) {
            request.setAttribute("cartQuantity", quantity(request, session, user));
        }
        chain.doFilter(request, response);
    }

    private long quantity(ServletRequest request, HttpSession session, SessionUserDTO user) {
        if (request.getAttribute("cart") instanceof CartDTO cart) return cart.getQuantity();
        if (request.getAttribute("checkout") instanceof CheckoutDTO checkout) return checkout.getCart().getQuantity();
        return user == null ? GuestCartUtil.quantity(session) : carts.countCustomerQuantity(user.getId());
    }
}
