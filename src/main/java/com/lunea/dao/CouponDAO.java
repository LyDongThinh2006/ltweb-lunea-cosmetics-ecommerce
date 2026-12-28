package com.lunea.dao;

import com.lunea.entity.CouponEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

public class CouponDAO {
    public Optional<CouponEntity> lockByCode(EntityManager em, String code) {
        String normalized = CouponEntity.normalizeCode(code);
        if (normalized.isEmpty()) {
            return Optional.empty();
        }
        TypedQuery<CouponEntity> query = em.createQuery(
                "SELECT c FROM CouponEntity c WHERE c.code = :code", CouponEntity.class);
        query.setParameter("code", normalized);
        query.setLockMode(LockModeType.PESSIMISTIC_WRITE);
        try {
            return Optional.of(query.getSingleResult());
        } catch (NoResultException failure) {
            return Optional.empty();
        }
    }

    public void release(EntityManager em, Long couponId) {
        CouponEntity coupon = em.find(CouponEntity.class, couponId, LockModeType.PESSIMISTIC_WRITE);
        if (coupon == null) {
            throw new IllegalStateException("Thiếu coupon: " + couponId);
        }
        coupon.releaseUsage();
    }

    public Optional<CouponEntity> lockById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(CouponEntity.class, id, LockModeType.PESSIMISTIC_WRITE));
    }

    public Optional<CouponEntity> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(CouponEntity.class, id));
    }

    public List<CouponEntity> findAll(EntityManager em) {
        return findPage(em, 0, Integer.MAX_VALUE);
    }

    public List<CouponEntity> findPage(EntityManager em, int offset, int limit) {
        TypedQuery<CouponEntity> query = em.createQuery(
                "SELECT c FROM CouponEntity c ORDER BY c.id DESC", CouponEntity.class);
        return query.setFirstResult(offset).setMaxResults(limit).getResultList();
    }

    public boolean existsByCode(EntityManager em, String code, Long excludeId) {
        String normalized = CouponEntity.normalizeCode(code);
        String jpql = excludeId == null
            ? "SELECT COUNT(c) FROM CouponEntity c WHERE c.code = :code"
            : "SELECT COUNT(c) FROM CouponEntity c WHERE c.code = :code AND c.id <> :excludeId";
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        query.setParameter("code", normalized);
        if (excludeId != null) {
            query.setParameter("excludeId", excludeId);
        }
        return query.getSingleResult() > 0;
    }
}
