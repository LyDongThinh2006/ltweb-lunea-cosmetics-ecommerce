package com.lunea.dao;

import com.lunea.dto.ProductFilterDTO;
import com.lunea.entity.ProductEntity;
import com.lunea.entity.ProductImageEntity;
import com.lunea.entity.enums.EProductStatus;
import com.lunea.exception.NotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class ProductDAO {
    public List<ProductEntity> searchForAdmin(EntityManager em, ProductFilterDTO filter, EProductStatus status) {
        return em.createQuery(
                """
                SELECT p FROM ProductEntity p JOIN FETCH p.brand JOIN FETCH p.category
                WHERE (:status IS NULL OR p.status = :status)
                  AND (:brandId IS NULL OR p.brand.id = :brandId)
                  AND (:categoryId IS NULL OR p.category.id = :categoryId)
                  AND (:keyword IS NULL OR LOWER(p.name) LIKE :keyword ESCAPE '!'
                       OR LOWER(p.slug) LIKE :keyword ESCAPE '!'
                       OR EXISTS (SELECT v.id FROM ProductVariantEntity v WHERE v.product = p
                                  AND LOWER(v.sku) LIKE :keyword ESCAPE '!'))
                ORDER BY p.id DESC
                """, ProductEntity.class)
                .setParameter("status", status)
                .setParameter("brandId", filter.getBrandId())
                .setParameter("categoryId", filter.getCategoryId())
                .setParameter("keyword", filter.getKeyword() == null ? null : toLikePattern(filter.getKeyword()))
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

    /** Lấy tối đa {@code limit} sản phẩm {@code ACTIVE} cùng danh mục (loại trừ sản phẩm hiện tại) cho P07. */
    public List<ProductEntity> findRelatedActiveByCategory(
        EntityManager em,
        Long categoryId,
        Long excludeProductId,
        int limit
    ) {
        if (categoryId == null) {
            return List.of();
        }
        return em.createQuery(
                "SELECT p FROM ProductEntity p "
                    + "JOIN FETCH p.brand "
                    + "JOIN FETCH p.category "
                    + "WHERE p.status = :status "
                    + "AND p.category.id = :categoryId "
                    + "AND p.id <> :excludeId "
                    + "ORDER BY p.id DESC",
                ProductEntity.class
            )
            .setParameter("status", EProductStatus.ACTIVE)
            .setParameter("categoryId", categoryId)
            .setParameter("excludeId", excludeProductId == null ? -1L : excludeProductId)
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

    // --- Tìm kiếm, lọc, phân trang công khai (P06) ---

    public long countActiveProducts(
        EntityManager em,
        ProductFilterDTO filter,
        Collection<Long> categoryIds
    ) {
        StringBuilder jpql = new StringBuilder(
            "SELECT COUNT(p.id) FROM ProductEntity p WHERE p.status = :status"
        );
        appendFilterConditions(jpql, filter, categoryIds);
        TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);
        bindFilterParameters(query, filter, categoryIds);
        return query.getSingleResult();
    }

    /**
     * Bước 1 của phân trang 2 bước: chỉ lấy danh sách {@code productId} theo đúng bộ lọc và sắp xếp
     * (không {@code JOIN FETCH} collection kèm {@code setMaxResults}).
     */
    public List<Long> searchActiveProductIds(
        EntityManager em,
        ProductFilterDTO filter,
        Collection<Long> categoryIds
    ) {
        StringBuilder jpql = new StringBuilder(
            "SELECT p.id FROM ProductEntity p "
                + "LEFT JOIN ProductVariantEntity v ON v.product = p AND v.isActive = true "
                + "WHERE p.status = :status"
        );
        appendFilterConditions(jpql, filter, categoryIds);
        jpql.append(" GROUP BY p.id, p.name ORDER BY ").append(resolveOrderBy(filter.getSort()));

        TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);
        bindFilterParameters(query, filter, categoryIds);
        query.setFirstResult(filter.getOffset());
        query.setMaxResults(filter.getPageSize());
        return query.getResultList();
    }

    /**
     * Nạp URL ảnh đại diện của nhiều sản phẩm trong 1 query cho trang chủ & danh sách (P06):
     * ưu tiên ảnh chung ({@code variant IS NULL}), sau đó ảnh chính ({@code isPrimary DESC}),
     * rồi {@code sortOrder ASC}.
     */
    public Map<Long, String> findPrimaryImageUrlsByProductIds(
        EntityManager em,
        List<Long> productIds
    ) {
        if (productIds == null || productIds.isEmpty()) {
            return Map.of();
        }
        List<Object[]> rows = em.createQuery(
                "SELECT img.product.id, img.url FROM ProductImageEntity img "
                    + "WHERE img.product.id IN :productIds "
                    + "ORDER BY img.product.id ASC, "
                    + "CASE WHEN img.variant IS NULL THEN 0 ELSE 1 END ASC, "
                    + "img.isPrimary DESC, img.sortOrder ASC, img.id ASC",
                Object[].class
            )
            .setParameter("productIds", productIds)
            .getResultList();
        Map<Long, String> primaryUrlByProductId = new HashMap<>();
        for (Object[] row : rows) {
            primaryUrlByProductId.putIfAbsent((Long) row[0], (String) row[1]);
        }
        return primaryUrlByProductId;
    }

    /** Đọc tồn kho hiện tại theo danh sách variantId trong 1 query để tránh N+1 (P06/P07). */
    public Map<Long, Integer> findStockByVariantIds(EntityManager em, List<Long> variantIds) {
        if (variantIds == null || variantIds.isEmpty()) {
            return Map.of();
        }
        List<Object[]> rows = em.createQuery(
                "SELECT i.variant.id, i.quantity FROM InventoryEntity i "
                    + "WHERE i.variant.id IN :variantIds",
                Object[].class
            )
            .setParameter("variantIds", variantIds)
            .getResultList();
        Map<Long, Integer> stockByVariantId = new HashMap<>();
        for (Object[] row : rows) {
            stockByVariantId.put((Long) row[0], ((Number) row[1]).intValue());
        }
        return stockByVariantId;
    }

    private static void appendFilterConditions(
        StringBuilder jpql,
        ProductFilterDTO filter,
        Collection<Long> categoryIds
    ) {
        if (filter.getKeyword() != null) {
            jpql.append(" AND (LOWER(p.name) LIKE :keyword ESCAPE '!' "
                + "OR LOWER(p.brand.name) LIKE :keyword ESCAPE '!' "
                + "OR LOWER(p.category.name) LIKE :keyword ESCAPE '!')");
        }
        if (categoryIds != null && !categoryIds.isEmpty()) {
            jpql.append(" AND p.category.id IN :categoryIds");
        }
        if (filter.getBrandId() != null) {
            jpql.append(" AND p.brand.id = :brandId");
        }
        if (filter.getSkinTypeId() != null) {
            jpql.append(" AND EXISTS ("
                + "SELECT 1 FROM ProductEntity ps JOIN ps.forSkinTypes st "
                + "WHERE ps.id = p.id AND st.id = :skinTypeId)");
        }
        if (filter.getMinPrice() != null || filter.getMaxPrice() != null) {
            jpql.append(" AND EXISTS ("
                + "SELECT 1 FROM ProductVariantEntity vf "
                + "WHERE vf.product = p AND vf.isActive = true");
            if (filter.getMinPrice() != null) {
                jpql.append(" AND vf.price >= :minPrice");
            }
            if (filter.getMaxPrice() != null) {
                jpql.append(" AND vf.price <= :maxPrice");
            }
            jpql.append(")");
        }
    }

    private static void bindFilterParameters(
        TypedQuery<?> query,
        ProductFilterDTO filter,
        Collection<Long> categoryIds
    ) {
        query.setParameter("status", EProductStatus.ACTIVE);
        if (filter.getKeyword() != null) {
            query.setParameter("keyword", toLikePattern(filter.getKeyword()));
        }
        if (categoryIds != null && !categoryIds.isEmpty()) {
            query.setParameter("categoryIds", categoryIds);
        }
        if (filter.getBrandId() != null) {
            query.setParameter("brandId", filter.getBrandId());
        }
        if (filter.getSkinTypeId() != null) {
            query.setParameter("skinTypeId", filter.getSkinTypeId());
        }
        if (filter.getMinPrice() != null) {
            query.setParameter("minPrice", filter.getMinPrice());
        }
        if (filter.getMaxPrice() != null) {
            query.setParameter("maxPrice", filter.getMaxPrice());
        }
    }

    private static String resolveOrderBy(String sort) {
        return switch (sort == null ? "" : sort) {
            case ProductFilterDTO.SORT_PRICE_ASC -> "MIN(v.price) ASC NULLS LAST, p.id DESC";
            case ProductFilterDTO.SORT_PRICE_DESC -> "MIN(v.price) DESC NULLS LAST, p.id DESC";
            case ProductFilterDTO.SORT_NAME_ASC -> "p.name ASC, p.id DESC";
            default -> "p.id DESC";
        };
    }

    private static String toLikePattern(String keyword) {
        String escaped = keyword
            .toLowerCase(Locale.ROOT)
            .replace("!", "!!")
            .replace("%", "!%")
            .replace("_", "!_");
        return "%" + escaped + "%";
    }

    // --- ProductImageEntity (P05, P06, P07) ---

    public List<ProductImageEntity> findImagesByProductId(EntityManager em, Long productId) {
        if (productId == null) {
            return List.of();
        }
        return em.createQuery(
                "SELECT img FROM ProductImageEntity img "
                    + "LEFT JOIN FETCH img.variant "
                    + "WHERE img.product.id = :productId "
                    + "ORDER BY img.isPrimary DESC, img.sortOrder ASC, img.id ASC",
                ProductImageEntity.class
            )
            .setParameter("productId", productId)
            .getResultList();
    }

    /** Lấy danh sách ảnh trong cùng 1 nhóm (ảnh chung khi variantId == null, hoặc ảnh của đúng 1 biến thể). */
    public List<ProductImageEntity> findImagesByGroup(EntityManager em, Long productId, Long variantId) {
        if (productId == null) {
            return List.of();
        }
        if (variantId == null) {
            return em.createQuery(
                    "SELECT img FROM ProductImageEntity img "
                        + "WHERE img.product.id = :productId AND img.variant IS NULL "
                        + "ORDER BY img.isPrimary DESC, img.sortOrder ASC, img.id ASC",
                    ProductImageEntity.class
                )
                .setParameter("productId", productId)
                .getResultList();
        }
        return em.createQuery(
                "SELECT img FROM ProductImageEntity img "
                    + "WHERE img.product.id = :productId AND img.variant.id = :variantId "
                    + "ORDER BY img.isPrimary DESC, img.sortOrder ASC, img.id ASC",
                ProductImageEntity.class
            )
            .setParameter("productId", productId)
            .setParameter("variantId", variantId)
            .getResultList();
    }

    public Optional<ProductImageEntity> findImageById(EntityManager em, Long imageId) {
        if (imageId == null) {
            return Optional.empty();
        }
        return em.createQuery(
                "SELECT img FROM ProductImageEntity img "
                    + "JOIN FETCH img.product "
                    + "LEFT JOIN FETCH img.variant "
                    + "WHERE img.id = :id",
                ProductImageEntity.class
            )
            .setParameter("id", imageId)
            .getResultList()
            .stream()
            .findFirst();
    }

    public ProductImageEntity requireImageById(EntityManager em, Long imageId) {
        return findImageById(em, imageId)
            .orElseThrow(() -> new NotFoundException("Không tìm thấy ảnh sản phẩm"));
    }

    /** Nạp ảnh chung của nhiều sản phẩm trong 1 query cho trang chủ & danh sách (P06), ưu tiên ảnh chính trước. */
    public List<ProductImageEntity> findGeneralImagesByProductIds(EntityManager em, List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return List.of();
        }
        return em.createQuery(
                "SELECT img FROM ProductImageEntity img "
                    + "WHERE img.product.id IN :productIds AND img.variant IS NULL "
                    + "ORDER BY img.product.id ASC, img.isPrimary DESC, img.sortOrder ASC, img.id ASC",
                ProductImageEntity.class
            )
            .setParameter("productIds", productIds)
            .getResultList();
    }

    public void createImage(EntityManager em, ProductImageEntity image) {
        em.persist(image);
    }

    public void deleteImage(EntityManager em, ProductImageEntity image) {
        em.remove(image);
    }
}
