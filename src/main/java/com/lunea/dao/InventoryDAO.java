package com.lunea.dao;

import com.lunea.entity.InventoryEntity;
import com.lunea.entity.ProductVariantEntity;
import jakarta.persistence.EntityManager;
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
        return em.createQuery(
                "UPDATE InventoryEntity i SET i.quantity = i.quantity - :q, i.version = i.version + 1 "
                    + "WHERE i.variant.id = :v AND i.quantity >= :q")
            .setParameter("q", qty)
            .setParameter("v", variantId)
            .executeUpdate() == 1;
    }

    public void increase(EntityManager em, Long variantId, int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        int rows = em.createQuery(
                "UPDATE InventoryEntity i SET i.quantity = i.quantity + :q, i.version = i.version + 1 "
                    + "WHERE i.variant.id = :v")
            .setParameter("q", qty)
            .setParameter("v", variantId)
            .executeUpdate();
        if (rows != 1) {
            throw new IllegalStateException("Thiếu bản ghi tồn kho: " + variantId);
        }
    }

    public Optional<InventoryEntity> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(InventoryEntity.class, id));
    }

    public Optional<InventoryEntity> findByVariantId(EntityManager em, Long variantId) {
        return em.createQuery("SELECT i FROM InventoryEntity i WHERE i.variant.id = :v", InventoryEntity.class)
            .setParameter("v", variantId)
            .getResultList()
            .stream()
            .findFirst();
    }

    public List<InventoryEntity> findAll(EntityManager em) {
        return em.createQuery("SELECT i FROM InventoryEntity i ORDER BY i.id ASC", InventoryEntity.class)
            .getResultList();
    }

    public List<InventoryEntity> findLowStock(EntityManager em) {
        return em.createQuery(
                "SELECT i FROM InventoryEntity i WHERE i.quantity <= i.minThreshold ORDER BY i.quantity ASC",
                InventoryEntity.class)
            .getResultList();
    }
}
