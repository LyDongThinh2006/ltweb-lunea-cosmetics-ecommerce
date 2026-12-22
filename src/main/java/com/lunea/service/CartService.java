package com.lunea.service;

import com.lunea.config.JpaConfig;
import com.lunea.dao.CartDAO;
import com.lunea.dto.CartDTO;
import com.lunea.entity.CartEntity;
import com.lunea.entity.CartItemEntity;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.ProductVariantEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import com.lunea.util.GuestCartUtil;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentMap;

public class CartService {
    private static final int MAX_QUANTITY = 99;
    private final CartDAO cartDao = new CartDAO();

    public CartDTO viewGuestCart(ConcurrentMap<Long, Integer> cart) {
        Map<Long, Integer> snapshot;
        synchronized (cart) {
            snapshot = Map.copyOf(cart);
        }
        return new CartDTO(cartDao.findGuestLines(snapshot));
    }

    public CartDTO viewCustomerCart(long customerId) {
        return new CartDTO(cartDao.findCustomerLines(customerId));
    }

    public void addGuestItem(ConcurrentMap<Long, Integer> cart, long variantId, int quantity) {
        addGuestItem(cart, variantId, quantity, null);
    }

    public void addGuestItem(ConcurrentMap<Long, Integer> cart, long variantId, int quantity, String productSlug) {
        synchronized (cart) {
            if (productSlug == null) {
                requireSellableVariant(variantId);
            } else {
                try (EntityManager em = JpaConfig.createEntityManager()) {
                    checkStock(em, variantId, cart.getOrDefault(variantId, 0) + quantity, productSlug);
                }
            }
            GuestCartUtil.add(cart, variantId, quantity);
        }
    }

    public void updateGuestItem(ConcurrentMap<Long, Integer> cart, long variantId, int quantity) {
        try (EntityManager em = JpaConfig.createEntityManager()) {
            requireSellableVariant(em, variantId);
            checkStock(em, variantId, quantity, null);
            GuestCartUtil.update(cart, variantId, quantity);
        }
    }

    public void removeGuestItem(ConcurrentMap<Long, Integer> cart, long variantId) {
        GuestCartUtil.remove(cart, variantId);
    }

    public void addCustomerItem(long customerId, long variantId, int quantity) {
        addCustomerItem(customerId, variantId, quantity, null);
    }

    public void addCustomerItem(long customerId, long variantId, int quantity, String productSlug) {
        validateVariantId(variantId);
        validateQuantity(quantity);
        TransactionUtil.execute(em -> {
            CustomerEntity customer = lockActiveCustomer(em, customerId);
            requireSellableVariant(em, variantId);
            CartEntity cart = lockOrCreateCart(em, customer);
            Optional<CartItemEntity> item = findItem(cart, variantId);
            int total = item.map(CartItemEntity::getQuantity).orElse(0) + quantity;
            if (productSlug != null) checkStock(em, variantId, total, productSlug);
            if (item.isEmpty()) {
                cart.addItem(em.getReference(ProductVariantEntity.class, variantId), quantity);
            } else {
                CartItemEntity existing = item.get();
                if (total > MAX_QUANTITY) {
                    throw new BusinessException("Số lượng trong giỏ không được vượt quá 99");
                }
                existing.changeQuantity(total);
            }
            return null;
        });
    }

    public void updateCustomerItem(long customerId, long variantId, int quantity) {
        validateVariantId(variantId);
        validateQuantity(quantity);
        TransactionUtil.execute(em -> {
            lockActiveCustomer(em, customerId);
            CartEntity cart = cartDao.lockByCustomer(em, customerId)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy giỏ hàng của khách"));
            requireSellableVariant(em, variantId);
            checkStock(em, variantId, quantity, null);
            findItem(cart, variantId)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy biến thể trong giỏ hàng"))
                    .changeQuantity(quantity);
            return null;
        });
    }

    public void removeCustomerItem(long customerId, long variantId) {
        validateVariantId(variantId);
        TransactionUtil.execute(em -> {
            lockActiveCustomer(em, customerId);
            cartDao.lockByCustomer(em, customerId)
                    .ifPresent(cart -> findItem(cart, variantId).ifPresent(cart::removeItem));
            return null;
        });
    }

    /** Nhận map gốc của phiên. Giữ map trong session để request đang chờ vẫn ghi vào cùng một giỏ. */
    public void merge(long customerId, Map<Long, Integer> guestCart) {
        synchronized (guestCart) {
            if (guestCart.isEmpty()) {
                return;
            }

            TransactionUtil.execute(em -> {
                CustomerEntity customer = lockActiveCustomer(em, customerId);
                CartEntity cart = lockOrCreateCart(em, customer);
                guestCart.forEach((variantId, quantity) -> {
                    validateVariantId(variantId);
                    validateQuantity(quantity);
                    if (cartDao.isVariantSellable(em, variantId)) {
                        Optional<CartItemEntity> item = findItem(cart, variantId);
                        if (item.isEmpty()) {
                            cart.addItem(em.getReference(ProductVariantEntity.class, variantId), quantity);
                        } else {
                            CartItemEntity existing = item.get();
                            existing.changeQuantity(Math.min(MAX_QUANTITY, existing.getQuantity() + quantity));
                        }
                    }
                });
                return null;
            });
            guestCart.clear();
        }
    }

    private CustomerEntity lockActiveCustomer(EntityManager em, long customerId) {
        CustomerEntity customer = cartDao.lockCustomer(em, customerId);
        if (customer == null || !customer.isActive()) {
            throw new ForbiddenException();
        }
        return customer;
    }

    private CartEntity lockOrCreateCart(EntityManager em, CustomerEntity customer) {
        return cartDao.lockByCustomer(em, customer.getId()).orElseGet(() -> {
            CartEntity cart = new CartEntity(customer);
            em.persist(cart);
            return cart;
        });
    }

    private Optional<CartItemEntity> findItem(CartEntity cart, long variantId) {
        return cart.getItems().stream()
                .filter(item -> item.getVariant().getId().equals(variantId))
                .findFirst();
    }

    private void validateVariantId(long variantId) {
        if (variantId <= 0) {
            throw new BusinessException("Biến thể không hợp lệ");
        }
    }

    private void validateQuantity(int quantity) {
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new BusinessException("Số lượng phải từ 1 đến 99");
        }
    }

    private void checkStock(EntityManager em, long variantId, int quantity, String productSlug) {
        int available = cartDao.availableQuantity(em, variantId, productSlug);
        if (quantity > available) {
            String message = available == 0 ? "Biến thể hiện không còn hàng."
                    : "Chỉ còn " + available + " sản phẩm. Vui lòng giảm số lượng.";
            throw new ValidationException(Map.of("quantity", message));
        }
    }

    private void requireSellableVariant(EntityManager em, long variantId) {
        if (!cartDao.isVariantSellable(em, variantId)) {
            throw new BusinessException("Biến thể không tồn tại hoặc đã ngừng bán");
        }
    }

    private void requireSellableVariant(long variantId) {
        if (variantId <= 0 || !cartDao.isVariantSellable(variantId)) {
            throw new BusinessException("Biến thể không tồn tại hoặc đã ngừng bán");
        }
    }
}
