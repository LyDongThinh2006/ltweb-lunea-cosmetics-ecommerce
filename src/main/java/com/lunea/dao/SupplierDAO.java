package com.lunea.dao;

import com.lunea.entity.SupplierEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public class SupplierDAO {
    public List<SupplierEntity> findAll(EntityManager em) {
        return em.createQuery("SELECT s FROM SupplierEntity s ORDER BY s.name ASC", SupplierEntity.class)
            .getResultList();
    }

    public Optional<SupplierEntity> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(SupplierEntity.class, id));
    }

    public Optional<SupplierEntity> lockById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(SupplierEntity.class, id, LockModeType.PESSIMISTIC_WRITE));
    }
}
