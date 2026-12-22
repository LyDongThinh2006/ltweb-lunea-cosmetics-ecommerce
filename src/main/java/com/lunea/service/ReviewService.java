package com.lunea.service;

import com.lunea.dao.OrderDAO;
import com.lunea.dao.ReviewDAO;
import com.lunea.dto.ReviewDTO;
import com.lunea.dto.ReviewFormDTO;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.ProductEntity;
import com.lunea.entity.ReviewEntity;
import com.lunea.entity.enums.EProductStatus;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Objects;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ReviewService {
    private static final Logger LOG = LoggerFactory.getLogger(ReviewService.class);

    @FunctionalInterface
    public interface CompletedPurchaseChecker {
        boolean hasCompletedPurchase(EntityManager em, Long customerId, Long productId);
    }

    private final ReviewDAO reviewDao = new ReviewDAO();
    private final CompletedPurchaseChecker completedPurchaseChecker;

    public ReviewService() {
        this(new OrderDAO()::hasCompletedPurchase);
    }

    public ReviewService(CompletedPurchaseChecker completedPurchaseChecker) {
        this.completedPurchaseChecker = Objects.requireNonNull(completedPurchaseChecker);
    }

    public Long create(Long customerId, ReviewFormDTO form) {
        try {
            return TransactionUtil.execute(em -> {
                CustomerEntity customer = lockActiveCustomer(em, customerId);
                ProductEntity product = em.find(ProductEntity.class, form.productId());
                if (product == null || product.getStatus() != EProductStatus.ACTIVE) {
                    throw new NotFoundException("Không tìm thấy sản phẩm");
                }

                boolean purchased = completedPurchaseChecker.hasCompletedPurchase(
                    em, customerId, form.productId());
                boolean alreadyReviewed = reviewDao.existsByCustomerAndProduct(
                    em, customerId, form.productId());
                ensureCanCreateReview(purchased, alreadyReviewed);

                ReviewEntity review = ReviewEntity.create(
                    customer, product, form.rating(), form.comment());
                em.persist(review);
                em.flush();
                return review.getId();
            });
        } catch (RuntimeException failure) {
            if (isUniqueConstraintViolation(failure)) {
                LOG.debug("Phát hiện đua ghi đánh giá trùng cho khách {} sản phẩm {}",
                    customerId, form.productId());
                throw new BusinessException("Bạn đã đánh giá sản phẩm này");
            }
            throw failure;
        }
    }

    public boolean canReview(Long customerId, Long productId) {
        return TransactionUtil.readSnapshot(em ->
                completedPurchaseChecker.hasCompletedPurchase(em, customerId, productId)
                && !reviewDao.existsByCustomerAndProduct(em, customerId, productId));
    }

    public List<ReviewDTO> listVisibleByProduct(Long productId) {
        return TransactionUtil.execute(em -> reviewDao.findVisibleByProduct(em, productId)
            .stream()
            .map(ReviewDTO::from)
            .toList());
    }

    public List<ReviewDTO> listForAdmin() {
        return TransactionUtil.execute(em -> reviewDao.findAllForAdmin(em)
            .stream()
            .map(ReviewDTO::from)
            .toList());
    }

    public void setHidden(Long reviewId, boolean hidden) {
        TransactionUtil.execute(em -> {
            ReviewEntity review = reviewDao.findById(em, reviewId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy đánh giá"));
            if (hidden) {
                review.hide();
            } else {
                review.show();
            }
            return null;
        });
    }

    public static void ensureCanCreateReview(boolean hasCompletedPurchase, boolean alreadyReviewed) {
        if (!hasCompletedPurchase) {
            throw new BusinessException(
                "Chỉ khách hàng đã hoàn tất đơn mua sản phẩm này mới có thể đánh giá");
        }
        if (alreadyReviewed) {
            throw new BusinessException("Bạn đã đánh giá sản phẩm này");
        }
    }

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
