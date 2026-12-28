package com.lunea.dao;

import com.lunea.entity.SupplierEntity;
import com.lunea.exception.NotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

public class SupplierDAO {
    public List<SupplierEntity> findAll(EntityManager em) {
        return findPage(em, 0, Integer.MAX_VALUE);
    }

    public List<SupplierEntity> findPage(EntityManager em, int offset, int limit) {
        TypedQuery<SupplierEntity> query = em.createQuery(
                "SELECT s FROM SupplierEntity s ORDER BY s.name ASC, s.id ASC", SupplierEntity.class);
        return query.setFirstResult(offset).setMaxResults(limit).getResultList();
    }

    public Optional<SupplierEntity> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(SupplierEntity.class, id));
    }

    public SupplierEntity requireById(EntityManager em, Long id) {
        return findById(em, id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy nhà cung cấp"));
    }

    public Optional<SupplierEntity> lockById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(SupplierEntity.class, id, LockModeType.PESSIMISTIC_WRITE));
    }

    public void create(EntityManager em, SupplierEntity supplier) {
        em.persist(supplier);
    }

    public void delete(EntityManager em, SupplierEntity supplier) {
        em.remove(supplier);
    }

    public boolean existsByName(EntityManager em, String name, Long excludeId) {
        String jpql = excludeId == null
                ? "SELECT COUNT(s) FROM SupplierEntity s WHERE LOWER(s.name) = LOWER(:name)"
                : "SELECT COUNT(s) FROM SupplierEntity s WHERE LOWER(s.name) = LOWER(:name) AND s.id <> :excludeId";
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        query.setParameter("name", name.trim());
        if (excludeId != null) {
            query.setParameter("excludeId", excludeId);
        }
        return query.getSingleResult() > 0;
    }

    public boolean hasPurchaseOrders(EntityManager em, Long supplierId) {
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(p) FROM PurchaseOrderEntity p WHERE p.supplier.id = :supplierId", Long.class);
        query.setParameter("supplierId", supplierId);
        return query.getSingleResult() > 0;
    }
}
