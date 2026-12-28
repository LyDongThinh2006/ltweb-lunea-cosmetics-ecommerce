package com.lunea.dao;

import com.lunea.entity.InventoryEntity;
import com.lunea.entity.ProductVariantEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

public class InventoryDAO {
    public InventoryEntity create(EntityManager em, ProductVariantEntity variant, int minThreshold) {
        InventoryEntity inventory = InventoryEntity.create(variant, minThreshold);
        em.persist(inventory);
        return inventory;
    }

    /** Trừ kho nguyên tử bằng JPQL bulk update. false = không đủ hàng. */
    public boolean decrease(EntityManager em, Long variantId, int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        Query query = em.createQuery(
                "UPDATE InventoryEntity i SET i.quantity = i.quantity - :q, i.version = i.version + 1 "
                    + "WHERE i.variant.id = :v AND i.quantity >= :q");
        query.setParameter("q", qty);
        query.setParameter("v", variantId);
        return query.executeUpdate() == 1;
    }

    public void increase(EntityManager em, Long variantId, int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        Query query = em.createQuery(
                "UPDATE InventoryEntity i SET i.quantity = i.quantity + :q, i.version = i.version + 1 "
                    + "WHERE i.variant.id = :v");
        query.setParameter("q", qty);
        query.setParameter("v", variantId);
        int rows = query.executeUpdate();
        if (rows != 1) {
            throw new IllegalStateException("Thiếu bản ghi tồn kho: " + variantId);
        }
    }

    public Optional<InventoryEntity> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(InventoryEntity.class, id));
    }

    public Optional<InventoryEntity> findByVariantId(EntityManager em, Long variantId) {
        TypedQuery<InventoryEntity> query = em.createQuery(
                "SELECT i FROM InventoryEntity i WHERE i.variant.id = :v", InventoryEntity.class);
        query.setParameter("v", variantId);
        try {
            return Optional.of(query.getSingleResult());
        } catch (NoResultException failure) {
            return Optional.empty();
        }
    }

    public List<InventoryEntity> findAll(EntityManager em) {
        TypedQuery<InventoryEntity> query = em.createQuery(
                "SELECT i FROM InventoryEntity i ORDER BY i.id ASC", InventoryEntity.class);
        return query.getResultList();
    }

    public List<InventoryEntity> findLowStock(EntityManager em) {
        TypedQuery<InventoryEntity> query = em.createQuery(
                "SELECT i FROM InventoryEntity i WHERE i.quantity < i.minThreshold ORDER BY i.quantity ASC",
                InventoryEntity.class);
        return query.getResultList();
    }

    public List<InventoryEntity> findAllWithProduct(EntityManager em) {
        return findPageWithProduct(em, false, 0, Integer.MAX_VALUE);
    }

    public List<InventoryEntity> findLowStockWithProduct(EntityManager em) {
        return findPageWithProduct(em, true, 0, Integer.MAX_VALUE);
    }

    public List<InventoryEntity> findPageWithProduct(EntityManager em, boolean lowStockOnly, int offset, int limit) {
        String from = "SELECT i FROM InventoryEntity i JOIN FETCH i.variant v JOIN FETCH v.product p ";
        String order = lowStockOnly ? "WHERE i.quantity < i.minThreshold ORDER BY i.quantity ASC, i.id ASC"
                : "ORDER BY p.name ASC, v.id ASC";
        return em.createQuery(from + order, InventoryEntity.class)
                .setFirstResult(offset).setMaxResults(limit).getResultList();
    }
}
