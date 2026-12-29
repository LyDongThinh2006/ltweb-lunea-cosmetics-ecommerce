package com.lunea.service;

import com.lunea.dao.ProductDAO;
import com.lunea.dao.UserDAO;
import com.lunea.dao.WishlistDAO;
import com.lunea.dto.WishlistItemDTO;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.ProductEntity;
import com.lunea.entity.WishlistEntity;
import com.lunea.entity.WishlistItemEntity;
import com.lunea.entity.enums.EProductStatus;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.util.PersistenceUtil;
import com.lunea.util.TransactionUtil;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WishlistService {
    private static final Logger LOG = LoggerFactory.getLogger(WishlistService.class);

    private final WishlistDAO wishlistDao = new WishlistDAO();
    private final ProductDAO productDao = new ProductDAO();
    private final UserDAO userDao = new UserDAO();

    // Lấy danh sách sản phẩm yêu thích của khách hàng và chuyển sang DTO để hiển thị ra JSP
    public List<WishlistItemDTO> list(Long customerId) {
        return TransactionUtil.execute(em -> {
            List<WishlistItemEntity> items = wishlistDao.findItemsByCustomer(em, customerId);
            if (items.isEmpty()) {
                return List.of();
            }
            List<Long> productIds = items.stream()
                .map(item -> item.getProduct().getId())
                .distinct()
                .toList();
            Map<Long, String> primaryImages = productDao.findPrimaryImageUrlsByProductIds(em, productIds);
            return items.stream()
                .map(item -> WishlistItemDTO.from(item, primaryImages.get(item.getProduct().getId())))
                .toList();
        });
    }


    public Set<Long> findProductIds(Long customerId) {
        return TransactionUtil.execute(em -> Set.copyOf(wishlistDao.findProductIds(em, customerId)));
    }

    // Thêm sản phẩm ACTIVE vào wishlist của khách (tự tạo wishlist nếu chưa có, bỏ qua nếu đã trùng)
    public void add(Long customerId, Long productId) {
        try {
            TransactionUtil.execute(em -> {
                CustomerEntity customer = userDao.lockActiveCustomer(em, customerId)
                    .orElseThrow(ForbiddenException::new);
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
            userDao.lockActiveCustomer(em, customerId).orElseThrow(ForbiddenException::new);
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

    // Kiểm tra lỗi có xuất phát từ vi phạm ràng buộc UNIQUE trong DB không
    public static boolean isUniqueConstraintViolation(Throwable failure) {
        return PersistenceUtil.isUniqueConstraintViolation(failure);
    }
}
