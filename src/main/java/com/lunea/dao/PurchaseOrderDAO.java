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

    public List<PurchaseOrderEntity> findAllWithDetails(EntityManager em) {
        return em.createQuery(
                "SELECT DISTINCT p FROM PurchaseOrderEntity p "
                    + "JOIN FETCH p.supplier "
                    + "JOIN FETCH p.createdBy "
                    + "LEFT JOIN FETCH p.items "
                    + "ORDER BY p.createdAt DESC, p.id DESC",
                PurchaseOrderEntity.class)
            .getResultList();
    }

    public List<PurchaseOrderEntity> findPageWithDetails(EntityManager em, int offset, int limit) {
        List<Long> ids = em.createQuery(
                "SELECT p.id FROM PurchaseOrderEntity p ORDER BY p.createdAt DESC, p.id DESC", Long.class)
                .setFirstResult(offset).setMaxResults(limit).getResultList();
        if (ids.isEmpty()) {
            return List.of();
        }
        return em.createQuery("""
                SELECT DISTINCT p FROM PurchaseOrderEntity p
                JOIN FETCH p.supplier
                JOIN FETCH p.createdBy
                LEFT JOIN FETCH p.items
                WHERE p.id IN :ids
                ORDER BY p.createdAt DESC, p.id DESC
                """, PurchaseOrderEntity.class).setParameter("ids", ids).getResultList();
    }

    public Optional<PurchaseOrderEntity> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(PurchaseOrderEntity.class, id));
    }

    public Optional<PurchaseOrderEntity> findByIdWithDetails(EntityManager em, Long id) {
        return em.createQuery(
                "SELECT DISTINCT p FROM PurchaseOrderEntity p "
                    + "JOIN FETCH p.supplier "
                    + "JOIN FETCH p.createdBy "
                    + "LEFT JOIN FETCH p.items i "
                    + "LEFT JOIN FETCH i.variant v "
                    + "LEFT JOIN FETCH v.product "
                    + "WHERE p.id = :id",
                PurchaseOrderEntity.class)
            .setParameter("id", id)
            .getResultList()
            .stream()
            .findFirst();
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
