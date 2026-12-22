package com.lunea.dao;

import com.lunea.entity.SupplierEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

public class SupplierDAO {
    public List<SupplierEntity> findAll(EntityManager em) {
        TypedQuery<SupplierEntity> query = em.createQuery(
                "SELECT s FROM SupplierEntity s ORDER BY s.name ASC", SupplierEntity.class);
        return query.getResultList();
    }

    public Optional<SupplierEntity> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(SupplierEntity.class, id));
    }

    public Optional<SupplierEntity> lockById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(SupplierEntity.class, id, LockModeType.PESSIMISTIC_WRITE));
    }
}
