package com.lunea.dao;

import com.lunea.entity.BrandEntity;
import com.lunea.exception.NotFoundException;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class BrandDAO {
    public List<BrandEntity> findAll(EntityManager em) {
        return em.createQuery("SELECT b FROM BrandEntity b ORDER BY b.name ASC, b.id ASC", BrandEntity.class)
                .getResultList();
    }

    public Optional<BrandEntity> findById(EntityManager em, Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(BrandEntity.class, id));
    }

    public BrandEntity requireById(EntityManager em, Long id) {
        return findById(em, id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy thương hiệu"));
    }

    public boolean existsByName(EntityManager em, String name) {
        Long count = em.createQuery("SELECT COUNT(b.id) FROM BrandEntity b WHERE LOWER(b.name) = :name", Long.class)
                .setParameter("name", name.trim().toLowerCase(Locale.ROOT))
                .getSingleResult();
        return count > 0;
    }

    public boolean existsByNameExcludingId(EntityManager em, String name, Long excludeId) {
        Long count = em
                .createQuery(
                        "SELECT COUNT(b.id) FROM BrandEntity b WHERE LOWER(b.name) = :name AND b.id <> :excludeId",
                        Long.class)
                .setParameter("name", name.trim().toLowerCase(Locale.ROOT))
                .setParameter("excludeId", excludeId)
                .getSingleResult();
        return count > 0;
    }

    public boolean hasProducts(EntityManager em, Long brandId) {
        Long count = em.createQuery("SELECT COUNT(p.id) FROM ProductEntity p WHERE p.brand.id = :brandId", Long.class)
                .setParameter("brandId", brandId)
                .getSingleResult();
        return count > 0;
    }

    public void create(EntityManager em, BrandEntity brand) {
        em.persist(brand);
    }

    public void delete(EntityManager em, BrandEntity brand) {
        em.remove(brand);
    }
}
