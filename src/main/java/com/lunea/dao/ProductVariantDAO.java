package com.lunea.dao;

import com.lunea.entity.ProductVariantAttributeEntity;
import com.lunea.entity.ProductVariantEntity;
import com.lunea.exception.NotFoundException;
import jakarta.persistence.EntityManager;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ProductVariantDAO {
    public List<ProductVariantEntity> findAllWithProduct(EntityManager em) {
        return em.createQuery(
                "SELECT v FROM ProductVariantEntity v JOIN FETCH v.product p ORDER BY p.name ASC, v.sku ASC",
                ProductVariantEntity.class).getResultList();
    }

    public Optional<ProductVariantEntity> findById(EntityManager em, Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(ProductVariantEntity.class, id));
    }

    public ProductVariantEntity requireById(EntityManager em, Long id) {
        return findById(em, id)
            .orElseThrow(() -> new NotFoundException("Không tìm thấy biến thể sản phẩm"));
    }

    public Optional<ProductVariantEntity> findByIdWithProduct(EntityManager em, Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return em.createQuery(
                "SELECT v FROM ProductVariantEntity v JOIN FETCH v.product WHERE v.id = :id",
                ProductVariantEntity.class
            )
            .setParameter("id", id)
            .getResultList()
            .stream()
            .findFirst();
    }

    public ProductVariantEntity requireByIdWithProduct(EntityManager em, Long id) {
        return findByIdWithProduct(em, id)
            .orElseThrow(() -> new NotFoundException("Không tìm thấy biến thể sản phẩm"));
    }

    public List<ProductVariantEntity> findByProductId(EntityManager em, Long productId) {
        if (productId == null) {
            return List.of();
        }
        return em.createQuery(
                "SELECT v FROM ProductVariantEntity v WHERE v.product.id = :productId ORDER BY v.id ASC",
                ProductVariantEntity.class
            )
            .setParameter("productId", productId)
            .getResultList();
    }

    public List<ProductVariantEntity> findActiveByProductId(EntityManager em, Long productId) {
        if (productId == null) {
            return List.of();
        }
        return em.createQuery(
                "SELECT v FROM ProductVariantEntity v "
                    + "WHERE v.product.id = :productId AND v.isActive = true "
                    + "ORDER BY v.price ASC, v.id ASC",
                ProductVariantEntity.class
            )
            .setParameter("productId", productId)
            .getResultList();
    }

    public List<ProductVariantEntity> findActiveByProductIds(EntityManager em, List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return List.of();
        }
        return em.createQuery(
                "SELECT v FROM ProductVariantEntity v "
                    + "WHERE v.product.id IN :productIds AND v.isActive = true "
                    + "ORDER BY v.price ASC, v.id ASC",
                ProductVariantEntity.class
            )
            .setParameter("productIds", productIds)
            .getResultList();
    }

    public Map<Long, Long> countByProductIds(EntityManager em, List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return Map.of();
        }
        List<Object[]> rows = em.createQuery(
                "SELECT v.product.id, COUNT(v.id) FROM ProductVariantEntity v "
                    + "WHERE v.product.id IN :productIds GROUP BY v.product.id",
                Object[].class
            )
            .setParameter("productIds", productIds)
            .getResultList();
        Map<Long, Long> countByProductId = new HashMap<>();
        for (Object[] row : rows) {
            countByProductId.put((Long) row[0], (Long) row[1]);
        }
        return countByProductId;
    }

    public boolean existsBySku(EntityManager em, String sku) {
        Long count = em.createQuery(
                "SELECT COUNT(v.id) FROM ProductVariantEntity v WHERE UPPER(v.sku) = :sku",
                Long.class
            )
            .setParameter("sku", normalizeSku(sku))
            .getSingleResult();
        return count > 0;
    }

    public boolean existsBySkuExcludingId(EntityManager em, String sku, Long excludeId) {
        Long count = em.createQuery(
                "SELECT COUNT(v.id) FROM ProductVariantEntity v "
                    + "WHERE UPPER(v.sku) = :sku AND v.id <> :excludeId",
                Long.class
            )
            .setParameter("sku", normalizeSku(sku))
            .setParameter("excludeId", excludeId)
            .getSingleResult();
        return count > 0;
    }

    public void create(EntityManager em, ProductVariantEntity variant) {
        em.persist(variant);
    }

    public List<ProductVariantAttributeEntity> findAttributesByVariantIds(
        EntityManager em,
        List<Long> variantIds
    ) {
        if (variantIds == null || variantIds.isEmpty()) {
            return List.of();
        }
        return em.createQuery(
                "SELECT pva FROM ProductVariantAttributeEntity pva "
                    + "JOIN FETCH pva.attributeValue av "
                    + "JOIN FETCH av.attribute "
                    + "WHERE pva.variant.id IN :variantIds "
                    + "ORDER BY av.attribute.name ASC, av.value ASC",
                ProductVariantAttributeEntity.class
            )
            .setParameter("variantIds", variantIds)
            .getResultList();
    }

    /** Gom tập attributeValueId theo từng biến thể khác cùng sản phẩm để kiểm tra trùng tổ hợp. */
    public Map<Long, Set<Long>> findAttributeValueSetsByProductId(
        EntityManager em,
        Long productId,
        Long excludeVariantId
    ) {
        String jpql = "SELECT pva.variant.id, pva.attributeValue.id "
            + "FROM ProductVariantAttributeEntity pva "
            + "WHERE pva.variant.product.id = :productId"
            + (excludeVariantId != null ? " AND pva.variant.id <> :excludeVariantId" : "");
        var query = em.createQuery(jpql, Object[].class)
            .setParameter("productId", productId);
        if (excludeVariantId != null) {
            query.setParameter("excludeVariantId", excludeVariantId);
        }
        Map<Long, Set<Long>> valueIdsByVariantId = new HashMap<>();
        for (Object[] row : query.getResultList()) {
            valueIdsByVariantId
                .computeIfAbsent((Long) row[0], key -> new HashSet<>())
                .add((Long) row[1]);
        }
        return valueIdsByVariantId;
    }

    public void addAttribute(EntityManager em, ProductVariantAttributeEntity link) {
        em.persist(link);
    }

    public void deleteAttributesByVariantId(EntityManager em, Long variantId) {
        em.createQuery("DELETE FROM ProductVariantAttributeEntity pva WHERE pva.variant.id = :variantId")
            .setParameter("variantId", variantId)
            .executeUpdate();
    }

    private static String normalizeSku(String sku) {
        return sku == null ? "" : sku.trim().toUpperCase(Locale.ROOT);
    }
}
