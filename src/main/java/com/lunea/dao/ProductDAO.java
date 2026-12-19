package com.lunea.dao;

import com.lunea.entity.ProductEntity;
import com.lunea.entity.enums.EProductStatus;
import com.lunea.exception.NotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ProductDAO {
    public List<ProductEntity> findAllForAdmin(EntityManager em) {
        return em.createQuery(
                "SELECT p FROM ProductEntity p "
                    + "JOIN FETCH p.brand "
                    + "JOIN FETCH p.category "
                    + "ORDER BY p.id DESC",
                ProductEntity.class
            )
            .getResultList();
    }

    public Optional<ProductEntity> findById(EntityManager em, Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(ProductEntity.class, id));
    }

    public ProductEntity requireById(EntityManager em, Long id) {
        return findById(em, id)
            .orElseThrow(() -> new NotFoundException("Không tìm thấy sản phẩm"));
    }

    public Optional<ProductEntity> findByIdWithDetails(EntityManager em, Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return em.createQuery(
                "SELECT DISTINCT p FROM ProductEntity p "
                    + "JOIN FETCH p.brand "
                    + "JOIN FETCH p.category "
                    + "LEFT JOIN FETCH p.forSkinTypes "
                    + "WHERE p.id = :id",
                ProductEntity.class
            )
            .setParameter("id", id)
            .getResultList()
            .stream()
            .findFirst();
    }

    public ProductEntity requireByIdWithDetails(EntityManager em, Long id) {
        return findByIdWithDetails(em, id)
            .orElseThrow(() -> new NotFoundException("Không tìm thấy sản phẩm"));
    }

    /** Khóa dòng sản phẩm (PESSIMISTIC_WRITE) khi đổi ảnh chính ở P05. */
    public ProductEntity lockById(EntityManager em, Long id) {
        if (id == null) {
            throw new NotFoundException("Không tìm thấy sản phẩm");
        }
        ProductEntity product = em.find(ProductEntity.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (product == null) {
            throw new NotFoundException("Không tìm thấy sản phẩm");
        }
        return product;
    }

    public boolean existsBySlug(EntityManager em, String slug) {
        Long count = em.createQuery(
                "SELECT COUNT(p.id) FROM ProductEntity p WHERE LOWER(p.slug) = :slug",
                Long.class
            )
            .setParameter("slug", slug.trim().toLowerCase(Locale.ROOT))
            .getSingleResult();
        return count > 0;
    }

    public boolean existsBySlugExcludingId(EntityManager em, String slug, Long excludeId) {
        Long count = em.createQuery(
                "SELECT COUNT(p.id) FROM ProductEntity p "
                    + "WHERE LOWER(p.slug) = :slug AND p.id <> :excludeId",
                Long.class
            )
            .setParameter("slug", slug.trim().toLowerCase(Locale.ROOT))
            .setParameter("excludeId", excludeId)
            .getSingleResult();
        return count > 0;
    }

    public void create(EntityManager em, ProductEntity product) {
        em.persist(product);
    }

    public Optional<ProductEntity> findActiveBySlugWithDetails(EntityManager em, String slug) {
        if (slug == null || slug.isBlank()) {
            return Optional.empty();
        }
        return em.createQuery(
                "SELECT DISTINCT p FROM ProductEntity p "
                    + "JOIN FETCH p.brand "
                    + "JOIN FETCH p.category "
                    + "LEFT JOIN FETCH p.forSkinTypes "
                    + "WHERE p.slug = :slug AND p.status = :status",
                ProductEntity.class
            )
            .setParameter("slug", slug.trim().toLowerCase(Locale.ROOT))
            .setParameter("status", EProductStatus.ACTIVE)
            .getResultList()
            .stream()
            .findFirst();
    }

    public List<ProductEntity> findLatestActive(EntityManager em, int limit) {
        return em.createQuery(
                "SELECT p FROM ProductEntity p "
                    + "JOIN FETCH p.brand "
                    + "JOIN FETCH p.category "
                    + "WHERE p.status = :status "
                    + "ORDER BY p.id DESC",
                ProductEntity.class
            )
            .setParameter("status", EProductStatus.ACTIVE)
            .setMaxResults(Math.max(1, limit))
            .getResultList();
    }

    public List<ProductEntity> findByIdsWithBrandAndCategory(EntityManager em, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return em.createQuery(
                "SELECT p FROM ProductEntity p "
                    + "JOIN FETCH p.brand "
                    + "JOIN FETCH p.category "
                    + "WHERE p.id IN :ids",
                ProductEntity.class
            )
            .setParameter("ids", ids)
            .getResultList();
    }
}
