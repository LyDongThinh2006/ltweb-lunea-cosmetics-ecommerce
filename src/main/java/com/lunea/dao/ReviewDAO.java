package com.lunea.dao;

import com.lunea.entity.ReviewEntity;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class ReviewDAO {

    // Hợp đồng cho module sản phẩm (P07): chỉ trả đánh giá chưa bị ẩn.
    public List<ReviewEntity> findVisibleByProduct(EntityManager em, Long productId) {
        return em.createQuery(
                "SELECT r FROM ReviewEntity r "
                    + "JOIN FETCH r.customer "
                    + "JOIN FETCH r.product "
                    + "WHERE r.product.id = :productId AND r.isHidden = false "
                    + "ORDER BY r.createdAt DESC, r.id DESC",
                ReviewEntity.class)
            .setParameter("productId", productId)
            .getResultList();
    }

    public List<ReviewEntity> findAllForAdmin(EntityManager em) {
        return em.createQuery(
                "SELECT r FROM ReviewEntity r "
                    + "JOIN FETCH r.product "
                    + "JOIN FETCH r.customer "
                    + "ORDER BY r.createdAt DESC, r.id DESC",
                ReviewEntity.class)
            .getResultList();
    }

    public Optional<ReviewEntity> findById(EntityManager em, Long reviewId) {
        return Optional.ofNullable(em.find(ReviewEntity.class, reviewId));
    }

    public boolean existsByCustomerAndProduct(EntityManager em, Long customerId, Long productId) {
        Long count = em.createQuery(
                "SELECT COUNT(r) FROM ReviewEntity r "
                    + "WHERE r.customer.id = :customerId AND r.product.id = :productId",
                Long.class)
            .setParameter("customerId", customerId)
            .setParameter("productId", productId)
            .getSingleResult();
        return count > 0;
    }
}
