package com.lunea.dao;

import com.lunea.entity.WishlistEntity;
import com.lunea.entity.WishlistItemEntity;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class WishlistDAO {

    public Optional<WishlistEntity> findByCustomerId(EntityManager em, Long customerId) {
        return em.createQuery(
                "SELECT w FROM WishlistEntity w WHERE w.customer.id = :customerId",
                WishlistEntity.class)
            .setParameter("customerId", customerId)
            .getResultList()
            .stream()
            .findFirst();
    }

    public List<WishlistItemEntity> findItemsByCustomer(EntityManager em, Long customerId) {
        return em.createQuery(
                "SELECT wi FROM WishlistItemEntity wi "
                    + "JOIN FETCH wi.product p "
                    + "JOIN FETCH p.brand "
                    + "JOIN FETCH p.category "
                    + "WHERE wi.wishlist.customer.id = :customerId "
                    + "ORDER BY wi.addedAt DESC, wi.id DESC",
                WishlistItemEntity.class)
            .setParameter("customerId", customerId)
            .getResultList();
    }

    public List<Long> findProductIds(EntityManager em, Long customerId) {
        return em.createQuery("""
                SELECT wi.product.id FROM WishlistItemEntity wi
                WHERE wi.wishlist.customer.id = :customerId
                """, Long.class).setParameter("customerId", customerId).getResultList();
    }

    public boolean existsItem(EntityManager em, Long wishlistId, Long productId) {
        Long count = em.createQuery(
                "SELECT COUNT(wi) FROM WishlistItemEntity wi "
                    + "WHERE wi.wishlist.id = :wishlistId AND wi.product.id = :productId",
                Long.class)
            .setParameter("wishlistId", wishlistId)
            .setParameter("productId", productId)
            .getSingleResult();
        return count > 0;
    }

    public int deleteItem(EntityManager em, Long wishlistId, Long productId) {
        return em.createQuery(
                "DELETE FROM WishlistItemEntity wi "
                    + "WHERE wi.wishlist.id = :wishlistId AND wi.product.id = :productId")
            .setParameter("wishlistId", wishlistId)
            .setParameter("productId", productId)
            .executeUpdate();
    }
}
