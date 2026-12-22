package com.lunea.service;

import com.lunea.dao.WishlistDAO;
import com.lunea.dto.WishlistItemDTO;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.ProductEntity;
import com.lunea.entity.WishlistEntity;
import com.lunea.entity.WishlistItemEntity;
import com.lunea.entity.enums.EProductStatus;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Set;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WishlistService {
    private static final Logger LOG = LoggerFactory.getLogger(WishlistService.class);

    private final WishlistDAO wishlistDao = new WishlistDAO();

    // Lấy danh sách sản phẩm yêu thích của khách hàng và chuyển sang DTO để hiển thị ra JSP
    public List<WishlistItemDTO> list(Long customerId) {
        return TransactionUtil.execute(em -> wishlistDao.findItemsByCustomer(em, customerId)
            .stream()
            .map(WishlistItemDTO::from)
            .toList());
    }


    public Set<Long> findProductIds(Long customerId) {
        return TransactionUtil.execute(em -> Set.copyOf(wishlistDao.findProductIds(em, customerId)));
    }

    // Thêm sản phẩm ACTIVE vào wishlist của khách (tự tạo wishlist nếu chưa có, bỏ qua nếu đã trùng)
    public void add(Long customerId, Long productId) {
        try {
            TransactionUtil.execute(em -> {
                CustomerEntity customer = lockActiveCustomer(em, customerId);
                ProductEntity product = em.find(ProductEntity.class, productId);
                ensureProductActive(product);

                WishlistEntity wishlist = wishlistDao.findByCustomerId(em, customerId)
                    .orElseGet(() -> {
                        WishlistEntity created = new WishlistEntity(customer);
                        em.persist(created);
                        em.flush();
                        return created;
                    });

                if (wishlistDao.existsItem(em, wishlist.getId(), productId)) {
                    return null;
                }

                WishlistItemEntity item = WishlistItemEntity.create(wishlist, product);
                em.persist(item);
                wishlist.touch();
                em.flush();
                return null;
            });
        } catch (RuntimeException failure) {
            if (isUniqueConstraintViolation(failure)) {
                LOG.debug("Bỏ qua đua ghi trùng sản phẩm {} trong wishlist của khách {}",
                    productId, customerId);
                return;
            }
            throw failure;
        }
    }

    public void remove(Long customerId, Long productId) {
        TransactionUtil.execute(em -> {
            lockActiveCustomer(em, customerId);
            wishlistDao.findByCustomerId(em, customerId).ifPresent(wishlist -> {
                int deleted = wishlistDao.deleteItem(em, wishlist.getId(), productId);
                if (deleted > 0) {
                    wishlist.touch();
                }
            });
            return null;
        });
    }

    public static void ensureProductActive(ProductEntity product) {
        if (product == null || product.getStatus() != EProductStatus.ACTIVE) {
            throw new NotFoundException("Không tìm thấy sản phẩm");
        }
    }

    // Kiểm tra lỗi có xuất phát từ vi phạm ràng buộc UNIQUE trong DB không (duyệt cả chuỗi nguyên nhân lồng nhau)
    public static boolean isUniqueConstraintViolation(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException) {
                return true;
            }
        }
        return false;
    }

    private CustomerEntity lockActiveCustomer(EntityManager em, Long customerId) {
        CustomerEntity customer = em.find(CustomerEntity.class, customerId, LockModeType.PESSIMISTIC_WRITE);
        if (customer == null || !customer.isActive()) {
            throw new ForbiddenException();
        }
        return customer;
    }
}
