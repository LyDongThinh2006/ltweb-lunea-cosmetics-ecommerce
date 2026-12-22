package com.lunea.service;

import com.lunea.dao.BrandDAO;
import com.lunea.dao.CategoryDAO;
import com.lunea.dao.ProductDAO;
import com.lunea.dao.ProductVariantDAO;
import com.lunea.dao.SkinTypeDAO;
import com.lunea.dto.BrandDTO;
import com.lunea.dto.CategoryDTO;
import com.lunea.dto.ImageDTO;
import com.lunea.dto.PageResult;
import com.lunea.dto.ProductCardDTO;
import com.lunea.dto.ProductDetailDTO;
import com.lunea.dto.ProductFilterDTO;
import com.lunea.dto.SkinTypeDTO;
import com.lunea.dto.VariantDTO;
import com.lunea.entity.CategoryEntity;
import com.lunea.entity.ProductEntity;
import com.lunea.entity.ProductVariantAttributeEntity;
import com.lunea.entity.ProductVariantEntity;
import com.lunea.entity.SkinTypeEntity;
import com.lunea.exception.NotFoundException;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Nghiệp vụ danh mục sản phẩm công khai cho khách hàng (P06 - Trang chủ, tìm kiếm, lọc, phân trang).
 *
 * <p>Mọi truy vấn chỉ lấy sản phẩm ở trạng thái {@code ACTIVE} và biến thể {@code isActive = true}.
 * Sử dụng phân trang 2 bước (ID trước, batch hydrate ảnh/giá/tồn kho sau) để tránh lỗi N+1
 * và không {@code JOIN FETCH} collection kèm {@code setMaxResults}.
 */
public class CatalogService {

    private final ProductDAO productDao;
    private final ProductVariantDAO variantDao;
    private final CategoryDAO categoryDao;
    private final BrandDAO brandDao;
    private final SkinTypeDAO skinTypeDao;

    public CatalogService() {
        this(
                new ProductDAO(),
                new ProductVariantDAO(),
                new CategoryDAO(),
                new BrandDAO(),
                new SkinTypeDAO()
        );
    }

    public CatalogService(
            ProductDAO productDao,
            ProductVariantDAO variantDao,
            CategoryDAO categoryDao,
            BrandDAO brandDao,
            SkinTypeDAO skinTypeDao
    ) {
        this.productDao = Objects.requireNonNull(productDao);
        this.variantDao = Objects.requireNonNull(variantDao);
        this.categoryDao = Objects.requireNonNull(categoryDao);
        this.brandDao = Objects.requireNonNull(brandDao);
        this.skinTypeDao = Objects.requireNonNull(skinTypeDao);
    }

    /**
     * Lấy danh sách sản phẩm mới nhất ở trạng thái {@code ACTIVE} cho trang chủ ({@code /home}).
     */
    public List<ProductCardDTO> getFeaturedProducts(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 24));
        return TransactionUtil.execute(em -> {
            List<ProductEntity> latest = productDao.findLatestActive(em, safeLimit);
            return buildProductCards(em, latest);
        });
    }

    /**
     * Lấy tối đa {@code limit} danh mục gốc cho phần danh mục nổi bật trên trang chủ.
     */
    public List<CategoryDTO> listFeaturedCategories(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 24));
        return TransactionUtil.execute(em -> categoryDao.findRoots(em).stream()
                .limit(safeLimit)
                .map(CategoryDTO::from)
                .toList());
    }

    public List<CategoryDTO> listAllCategories() {
        return TransactionUtil.execute(em -> categoryDao.findAll(em).stream()
                .map(CategoryDTO::from)
                .toList());
    }

    public List<BrandDTO> listAllBrands() {
        return TransactionUtil.execute(em -> brandDao.findAll(em).stream()
                .map(BrandDTO::from)
                .toList());
    }

    public List<SkinTypeDTO> listAllSkinTypes() {
        return TransactionUtil.execute(em -> skinTypeDao.findAll(em).stream()
                .map(SkinTypeDTO::from)
                .toList());
    }

    /**
     * Tìm kiếm, lọc đa tiêu chí, sắp xếp (whitelist) và phân trang 2 bước cho {@code GET /products}.
     */
    public PageResult<ProductCardDTO> searchProducts(ProductFilterDTO rawFilter) {
        ProductFilterDTO filter = rawFilter != null
                ? rawFilter
                : new ProductFilterDTO(null, null, null, null, null, null, null,
                        ProductFilterDTO.DEFAULT_PAGE, ProductFilterDTO.DEFAULT_PAGE_SIZE);

        if (filter.isPriceRangeInvalid()) {
            return PageResult.empty(filter.getPage(), filter.getPageSize());
        }

        return TransactionUtil.execute(em -> {
            Set<Long> categorySubtreeIds = null;
            if (filter.getCategoryId() != null) {
                categorySubtreeIds = resolveCategorySubtreeIds(
                        categoryDao.findAll(em),
                        filter.getCategoryId()
                );
                if (categorySubtreeIds.isEmpty()) {
                    return PageResult.empty(filter.getPage(), filter.getPageSize());
                }
            }

            long totalItems = productDao.countActiveProducts(em, filter, categorySubtreeIds);
            if (totalItems == 0L) {
                return PageResult.empty(filter.getPage(), filter.getPageSize());
            }

            int totalPages = (int) ((totalItems + filter.getPageSize() - 1L) / filter.getPageSize());
            if (filter.getPage() > totalPages) {
                return PageResult.of(List.of(), filter.getPage(), filter.getPageSize(), totalItems);
            }

            // Bước 1: Chỉ truy vấn danh sách ID theo đúng trang và thứ tự sắp xếp.
            List<Long> pageIds = productDao.searchActiveProductIds(em, filter, categorySubtreeIds);
            if (pageIds.isEmpty()) {
                return PageResult.of(List.of(), filter.getPage(), filter.getPageSize(), totalItems);
            }

            // Bước 2: Nạp đầy đủ Product + Brand + Category theo danh sách ID và giữ đúng thứ tự bước 1.
            Map<Long, ProductEntity> productById = productDao.findByIdsWithBrandAndCategory(em, pageIds)
                    .stream()
                    .collect(Collectors.toMap(ProductEntity::getId, Function.identity()));

            List<ProductEntity> orderedProducts = new ArrayList<>(pageIds.size());
            for (Long id : pageIds) {
                ProductEntity product = productById.get(id);
                if (product != null) {
                    orderedProducts.add(product);
                }
            }

            List<ProductCardDTO> cards = buildProductCards(em, orderedProducts);
            return PageResult.of(cards, filter.getPage(), filter.getPageSize(), totalItems);
        });
    }

    /**
     * Tải đầy đủ thông tin chi tiết sản phẩm {@code ACTIVE} theo {@code slug} (P07 - {@code GET /product?slug=...}).
     *
     * <p>Nếu {@code slug} rỗng, không tồn tại hoặc sản phẩm đang {@code HIDDEN} thì ném {@link NotFoundException} (404).
     */
    public ProductDetailDTO getProductDetail(String slug) {
        if (slug == null || slug.isBlank()) {
            throw new NotFoundException("Không tìm thấy sản phẩm");
        }
        return TransactionUtil.execute(em -> {
            ProductEntity product = productDao.findActiveBySlugWithDetails(em, slug)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy sản phẩm"));

            List<ProductVariantEntity> activeVariants =
                    variantDao.findActiveByProductId(em, product.getId());
            List<Long> variantIds = activeVariants.stream()
                    .map(ProductVariantEntity::getId)
                    .toList();

            Map<Long, Integer> stockByVariantId =
                    productDao.findStockByVariantIds(em, variantIds);

            Map<Long, Map<String, String>> attributesByVariantId = new HashMap<>();
            for (ProductVariantAttributeEntity link : variantDao.findAttributesByVariantIds(em, variantIds)) {
                attributesByVariantId
                        .computeIfAbsent(link.getVariant().getId(), ignored -> new LinkedHashMap<>())
                        .put(
                                link.getAttributeValue().getAttribute().getName(),
                                link.getAttributeValue().getValue()
                        );
            }

            List<ImageDTO> rawImages = productDao.findImagesByProductId(em, product.getId())
                    .stream()
                    .map(ImageDTO::from)
                    .toList();
            // Sắp xếp gallery: ảnh chung trước, sau đó đến ảnh của từng biến thể.
            List<ImageDTO> orderedImages = new ArrayList<>(rawImages.size());
            for (ImageDTO img : rawImages) {
                if (img.isGeneral()) {
                    orderedImages.add(img);
                }
            }
            for (ImageDTO img : rawImages) {
                if (!img.isGeneral()) {
                    orderedImages.add(img);
                }
            }

            String generalPrimaryUrl = resolveGeneralPrimaryImageUrl(orderedImages);

            List<VariantDTO> variantDtos = new ArrayList<>(activeVariants.size());
            for (ProductVariantEntity variant : activeVariants) {
                int stock = stockByVariantId.getOrDefault(variant.getId(), 0);
                Map<String, String> attrs = attributesByVariantId.getOrDefault(variant.getId(), Map.of());
                String variantImageUrl = resolveVariantPrimaryImageUrl(
                        orderedImages,
                        variant.getId(),
                        generalPrimaryUrl
                );
                variantDtos.add(new VariantDTO(
                        variant.getId(),
                        variant.getSku(),
                        variant.getVariantName(),
                        variant.getPrice(),
                        stock,
                        variant.isSellable(),
                        attrs,
                        variantImageUrl
                ));
            }

            VariantDTO defaultVariant = selectDefaultVariant(variantDtos);
            String defaultImageUrl = defaultVariant != null && defaultVariant.getPrimaryImageUrl() != null
                    ? defaultVariant.getPrimaryImageUrl()
                    : generalPrimaryUrl;

            List<SkinTypeDTO> skinTypes = product.getForSkinTypes().stream()
                    .sorted(Comparator.comparing(SkinTypeEntity::getName, String.CASE_INSENSITIVE_ORDER))
                    .map(SkinTypeDTO::from)
                    .toList();

            return new ProductDetailDTO(
                    product.getId(),
                    product.getName(),
                    product.getSlug(),
                    product.getBrand().getId(),
                    product.getBrand().getName(),
                    product.getBrand().getOrigin(),
                    product.getCategory().getId(),
                    product.getCategory().getName(),
                    product.getDescription(),
                    product.getIngredients(),
                    product.getUsageGuide(),
                    skinTypes,
                    orderedImages,
                    variantDtos,
                    defaultVariant,
                    defaultImageUrl
            );
        });
    }

    /**
     * Lấy tối đa {@code limit} sản phẩm liên quan (cùng danh mục, trạng thái {@code ACTIVE}) cho P07.
     */
    public List<ProductCardDTO> getRelatedProducts(Long categoryId, Long excludeProductId, int limit) {
        if (categoryId == null) {
            return List.of();
        }
        int safeLimit = Math.max(1, Math.min(limit, 12));
        return TransactionUtil.execute(em -> {
            List<ProductEntity> related = productDao.findRelatedActiveByCategory(
                    em,
                    categoryId,
                    excludeProductId,
                    safeLimit
            );
            return buildProductCards(em, related);
        });
    }

    static String resolveGeneralPrimaryImageUrl(List<ImageDTO> orderedImages) {
        if (orderedImages == null || orderedImages.isEmpty()) {
            return null;
        }
        for (ImageDTO img : orderedImages) {
            if (img.isGeneral() && img.isPrimary()) {
                return img.getUrl();
            }
        }
        for (ImageDTO img : orderedImages) {
            if (img.isGeneral()) {
                return img.getUrl();
            }
        }
        return orderedImages.get(0).getUrl();
    }

    static String resolveVariantPrimaryImageUrl(
            List<ImageDTO> orderedImages,
            Long variantId,
            String fallbackUrl
    ) {
        if (orderedImages != null && variantId != null) {
            for (ImageDTO img : orderedImages) {
                if (variantId.equals(img.getVariantId()) && img.isPrimary()) {
                    return img.getUrl();
                }
            }
            for (ImageDTO img : orderedImages) {
                if (variantId.equals(img.getVariantId())) {
                    return img.getUrl();
                }
            }
        }
        return fallbackUrl;
    }

    static VariantDTO selectDefaultVariant(List<VariantDTO> variants) {
        if (variants == null || variants.isEmpty()) {
            return null;
        }
        for (VariantDTO variant : variants) {
            if (variant.isInStock()) {
                return variant;
            }
        }
        return variants.get(0);
    }

    /**
     * Gom danh mục được chọn cùng toàn bộ danh mục con/cháu (BFS có tập đã thăm để tránh lặp vô hạn).
     * Trả về tập rỗng nếu {@code rootCategoryId} không tồn tại trong hệ thống.
     */
    static Set<Long> resolveCategorySubtreeIds(List<CategoryEntity> allCategories, Long rootCategoryId) {
        if (rootCategoryId == null || allCategories == null || allCategories.isEmpty()) {
            return Set.of();
        }
        boolean rootExists = false;
        Map<Long, List<Long>> childrenByParentId = new HashMap<>();
        for (CategoryEntity category : allCategories) {
            if (rootCategoryId.equals(category.getId())) {
                rootExists = true;
            }
            CategoryEntity parent = category.getParent();
            if (parent != null && parent.getId() != null) {
                childrenByParentId
                        .computeIfAbsent(parent.getId(), ignored -> new ArrayList<>())
                        .add(category.getId());
            }
        }
        if (!rootExists) {
            return Set.of();
        }

        Set<Long> visited = new LinkedHashSet<>();
        Deque<Long> queue = new ArrayDeque<>();
        visited.add(rootCategoryId);
        queue.add(rootCategoryId);
        while (!queue.isEmpty()) {
            Long currentId = queue.poll();
            for (Long childId : childrenByParentId.getOrDefault(currentId, List.of())) {
                if (visited.add(childId)) {
                    queue.add(childId);
                }
            }
        }
        return visited;
    }

    private List<ProductCardDTO> buildProductCards(EntityManager em, List<ProductEntity> products) {
        if (products == null || products.isEmpty()) {
            return List.of();
        }
        List<Long> productIds = products.stream()
                .map(ProductEntity::getId)
                .toList();

        Map<Long, String> primaryImageByProductId =
                productDao.findPrimaryImageUrlsByProductIds(em, productIds);

        List<ProductVariantEntity> activeVariants =
                variantDao.findActiveByProductIds(em, productIds);

        List<Long> variantIds = activeVariants.stream()
                .map(ProductVariantEntity::getId)
                .toList();
        Map<Long, Integer> stockByVariantId =
                productDao.findStockByVariantIds(em, variantIds);

        Map<Long, List<ProductVariantEntity>> variantsByProductId = new HashMap<>();
        for (ProductVariantEntity variant : activeVariants) {
            variantsByProductId
                    .computeIfAbsent(variant.getProduct().getId(), ignored -> new ArrayList<>())
                    .add(variant);
        }

        List<ProductCardDTO> cards = new ArrayList<>(products.size());
        for (ProductEntity product : products) {
            List<ProductVariantEntity> variants =
                    variantsByProductId.getOrDefault(product.getId(), List.of());

            BigDecimal minPrice = null;
            BigDecimal maxPrice = null;
            boolean inStock = false;
            for (ProductVariantEntity variant : variants) {
                BigDecimal price = variant.getPrice();
                if (price != null) {
                    if (minPrice == null || price.compareTo(minPrice) < 0) {
                        minPrice = price;
                    }
                    if (maxPrice == null || price.compareTo(maxPrice) > 0) {
                        maxPrice = price;
                    }
                }
                if (!inStock && stockByVariantId.getOrDefault(variant.getId(), 0) > 0) {
                    inStock = true;
                }
            }

            cards.add(new ProductCardDTO(
                    product.getId(),
                    product.getName(),
                    product.getSlug(),
                    product.getBrand().getName(),
                    product.getCategory().getName(),
                    primaryImageByProductId.get(product.getId()),
                    minPrice,
                    maxPrice,
                    inStock
            ));
        }
        return cards;
    }
}
