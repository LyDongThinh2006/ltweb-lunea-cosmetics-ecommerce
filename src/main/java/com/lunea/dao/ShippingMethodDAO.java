package com.lunea.dao;

import com.lunea.entity.ShippingMethodEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.NotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

public class ShippingMethodDAO {
    public ShippingMethodEntity lockActive(EntityManager em, Long shippingMethodId) {
        if (shippingMethodId == null) {
            throw new BusinessException("Vui lòng chọn phương thức vận chuyển");
        }
        ShippingMethodEntity method = em.find(ShippingMethodEntity.class, shippingMethodId, LockModeType.PESSIMISTIC_WRITE);
        if (method == null) {
            throw new NotFoundException("Phương thức vận chuyển không tồn tại");
        }
        if (!method.isActive()) {
            throw new BusinessException("Phương thức vận chuyển hiện không khả dụng");
        }
        return method;
    }

    public Optional<ShippingMethodEntity> lockById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(ShippingMethodEntity.class, id, LockModeType.PESSIMISTIC_WRITE));
    }

    public Optional<ShippingMethodEntity> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(ShippingMethodEntity.class, id));
    }

    public List<ShippingMethodEntity> findAllActive(EntityManager em) {
        TypedQuery<ShippingMethodEntity> query = em.createQuery(
                "SELECT s FROM ShippingMethodEntity s WHERE s.isActive = true ORDER BY s.baseFee ASC, s.id ASC",
                ShippingMethodEntity.class);
        return query.getResultList();
    }

    public List<ShippingMethodEntity> findAll(EntityManager em) {
        return findPage(em, 0, Integer.MAX_VALUE);
    }

    public List<ShippingMethodEntity> findPage(EntityManager em, int offset, int limit) {
        TypedQuery<ShippingMethodEntity> query = em.createQuery(
                "SELECT s FROM ShippingMethodEntity s ORDER BY s.id ASC", ShippingMethodEntity.class);
        return query.setFirstResult(offset).setMaxResults(limit).getResultList();
    }

    public boolean existsByName(EntityManager em, String name, Long excludeId) {
        String jpql = excludeId == null
            ? "SELECT COUNT(s) FROM ShippingMethodEntity s WHERE LOWER(s.name) = LOWER(:name)"
            : "SELECT COUNT(s) FROM ShippingMethodEntity s WHERE LOWER(s.name) = LOWER(:name) AND s.id <> :excludeId";
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        query.setParameter("name", name.trim());
        if (excludeId != null) {
            query.setParameter("excludeId", excludeId);
        }
        return query.getSingleResult() > 0;
    }
}
