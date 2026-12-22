package com.lunea.dao;

import com.lunea.entity.PurchaseOrderEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

public class PurchaseOrderDAO {
    public List<PurchaseOrderEntity> findAll(EntityManager em) {
        TypedQuery<PurchaseOrderEntity> query = em.createQuery(
                "SELECT p FROM PurchaseOrderEntity p ORDER BY p.createdAt DESC, p.id DESC",
                PurchaseOrderEntity.class);
        return query.getResultList();
    }

    public Optional<PurchaseOrderEntity> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(PurchaseOrderEntity.class, id));
    }

    public Optional<PurchaseOrderEntity> lockById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(PurchaseOrderEntity.class, id, LockModeType.PESSIMISTIC_WRITE));
    }

    public boolean existsByOrderCode(EntityManager em, String orderCode) {
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(p) FROM PurchaseOrderEntity p WHERE p.orderCode = :code",
                Long.class);
        query.setParameter("code", orderCode.trim());
        return query.getSingleResult() > 0;
    }
}
