package com.lunea.util;

import com.lunea.exception.BusinessException;
import com.lunea.exception.NotFoundException;
import jakarta.servlet.http.HttpSession;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class GuestCartUtil {
    private static final String SESSION_KEY = "guestCart";
    private static final int MAX_QUANTITY = 99;

    private GuestCartUtil() { }

    // Khóa bước khởi tạo để hai request dùng chung giỏ kể cả khi Tomcat trả wrapper session khác nhau.
    @SuppressWarnings("unchecked")
    public static synchronized ConcurrentMap<Long, Integer> getOrCreate(HttpSession session) {
        var cart = (ConcurrentMap<Long, Integer>) session.getAttribute(SESSION_KEY);
        if (cart == null) {
            cart = new ConcurrentHashMap<>();
            session.setAttribute(SESSION_KEY, cart);
        }
        return cart;
    }

    public static long quantity(HttpSession session) {
        if (session.getAttribute(SESSION_KEY) == null) return 0;
        var cart = getOrCreate(session);
        synchronized (cart) {
            return cart.values().stream().mapToLong(Integer::longValue).sum();
        }
    }

    public static void add(ConcurrentMap<Long, Integer> cart, long variantId, int quantity) {
        validateItem(variantId, quantity);
        // Cùng khóa với CartService.merge để lượt thêm mới không bị xóa sau commit.
        synchronized (cart) {
            cart.merge(variantId, quantity, (current, additional) -> {
                if (current > MAX_QUANTITY - additional) {
                    throw new BusinessException("Số lượng trong giỏ không được vượt quá 99");
                }
                return current + additional;
            });
        }
    }

    public static void update(ConcurrentMap<Long, Integer> cart, long variantId, int quantity) {
        validateItem(variantId, quantity);
        synchronized (cart) {
            if (cart.replace(variantId, quantity) == null) {
                throw new NotFoundException("Không tìm thấy biến thể trong giỏ hàng");
            }
        }
    }

    public static void remove(ConcurrentMap<Long, Integer> cart, long variantId) {
        validateVariantId(variantId);
        synchronized (cart) {
            cart.remove(variantId);
        }
    }

    private static void validateItem(long variantId, int quantity) {
        validateVariantId(variantId);
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new BusinessException("Số lượng phải từ 1 đến 99");
        }
    }

    private static void validateVariantId(long variantId) {
        if (variantId <= 0) {
            throw new BusinessException("Biến thể không hợp lệ");
        }
    }
}
