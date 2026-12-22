package com.lunea.dao;

import com.lunea.entity.RegionEntity;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class RegionDAO {
    public Optional<RegionEntity> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(RegionEntity.class, id));
    }

    public List<RegionEntity> findRoots(EntityManager em) {
        return em.createQuery(
            "SELECT r FROM RegionEntity r WHERE r.parent IS NULL ORDER BY r.name ASC", RegionEntity.class
        ).getResultList();
    }

    public List<RegionEntity> findByParent(EntityManager em, Long parentId) {
        return em.createQuery(
            "SELECT r FROM RegionEntity r WHERE r.parent.id = :parentId ORDER BY r.name ASC"
            , RegionEntity.class
        ).setParameter("parentId", parentId).getResultList();
    }

    public boolean isLeaf(EntityManager em, Long regionId) {
        Long childCount = em.createQuery(
            "SELECT COUNT(r) FROM RegionEntity r WHERE r.parent.id = :id",
            Long.class
        ).setParameter("id", regionId).getSingleResult();
        return childCount == 0;
    }
}
