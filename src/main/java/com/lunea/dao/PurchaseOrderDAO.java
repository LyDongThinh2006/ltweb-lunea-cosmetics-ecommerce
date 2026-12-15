package com.lunea.dao;

import com.lunea.entity.PurchaseOrderEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public class PurchaseOrderDAO {
    public List<PurchaseOrderEntity> findAll(EntityManager em) {
        return em.createQuery(
                "SELECT p FROM PurchaseOrderEntity p ORDER BY p.createdAt DESC, p.id DESC",
                PurchaseOrderEntity.class)
            .getResultList();
    }

    public Optional<PurchaseOrderEntity> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(PurchaseOrderEntity.class, id));
    }

    public Optional<PurchaseOrderEntity> lockById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(PurchaseOrderEntity.class, id, LockModeType.PESSIMISTIC_WRITE));
    }

    public boolean existsByOrderCode(EntityManager em, String orderCode) {
        Long count = em.createQuery(
                "SELECT COUNT(p) FROM PurchaseOrderEntity p WHERE p.orderCode = :code",
                Long.class)
            .setParameter("code", orderCode.trim())
            .getSingleResult();
        return count > 0;
    }
}
