package com.lunea.dao;

import com.lunea.entity.SkinTypeEntity;
import com.lunea.exception.NotFoundException;
import jakarta.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class SkinTypeDAO {
    public List<SkinTypeEntity> findAll(EntityManager em) {
        return em.createQuery(
                "SELECT s FROM SkinTypeEntity s ORDER BY s.name ASC", SkinTypeEntity.class)
                .getResultList();
    }

    public Optional<SkinTypeEntity> findById(EntityManager em, Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(SkinTypeEntity.class, id));
    }

    public SkinTypeEntity requireById(EntityManager em, Long id) {
        return findById(em, id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy loại da"));
    }

    public List<SkinTypeEntity> findByIds(EntityManager em, Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return em.createQuery(
                "SELECT s FROM SkinTypeEntity s WHERE s.id IN :ids ORDER BY s.name ASC",
                SkinTypeEntity.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    public boolean existsByName(EntityManager em, String name) {
        Long count = em.createQuery(
                "SELECT COUNT(s.id) FROM SkinTypeEntity s WHERE LOWER(s.name) = :name", Long.class)
                .setParameter("name", name.trim().toLowerCase(Locale.ROOT))
                .getSingleResult();
        return count > 0;
    }

    public boolean existsByNameExcludingId(EntityManager em, String name, Long excludeId) {
        Long count = em.createQuery(
                "SELECT COUNT(s.id) FROM SkinTypeEntity s "
                        + "WHERE LOWER(s.name) = :name AND s.id <> :excludeId",
                Long.class)
                .setParameter("name", name.trim().toLowerCase(Locale.ROOT))
                .setParameter("excludeId", excludeId)
                .getSingleResult();
        return count > 0;
    }

    public boolean hasProducts(EntityManager em, Long skinTypeId) {
        Long count = em.createQuery(
                "SELECT COUNT(p.id) FROM ProductEntity p "
                        + "JOIN p.forSkinTypes s WHERE s.id = :skinTypeId",
                Long.class)
                .setParameter("skinTypeId", skinTypeId)
                .getSingleResult();
        return count > 0;
    }

    public void create(EntityManager em, SkinTypeEntity skinType) {
        em.persist(skinType);
    }

    public void delete(EntityManager em, SkinTypeEntity skinType) {
        em.remove(skinType);
    }
}