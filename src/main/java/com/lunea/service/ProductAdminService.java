package com.lunea.service;

import com.lunea.dao.AttributeDAO;
import com.lunea.dao.BrandDAO;
import com.lunea.dao.CategoryDAO;
import com.lunea.dao.InventoryDAO;
import com.lunea.dao.ProductDAO;
import com.lunea.dao.ProductVariantDAO;
import com.lunea.dao.SkinTypeDAO;
import com.lunea.dto.AttributeDTO;
import com.lunea.dto.BrandDTO;
import com.lunea.dto.CategoryDTO;
import com.lunea.dto.ImageDTO;
import com.lunea.dto.ProductAdminDTO;
import com.lunea.dto.ProductFilterDTO;
import com.lunea.dto.ProductFormDTO;
import com.lunea.dto.ProductImageFormDTO;
import com.lunea.dto.SkinTypeDTO;
import com.lunea.dto.VariantAdminDTO;
import com.lunea.dto.VariantFormDTO;
import com.lunea.entity.BrandEntity;
import com.lunea.entity.CategoryEntity;
import com.lunea.entity.InventoryEntity;
import com.lunea.entity.ProductAttributeEntity;
import com.lunea.entity.ProductAttributeValueEntity;
import com.lunea.entity.ProductEntity;
import com.lunea.entity.ProductImageEntity;
import com.lunea.entity.ProductVariantAttributeEntity;
import com.lunea.entity.ProductVariantEntity;
import com.lunea.entity.SkinTypeEntity;
import com.lunea.entity.enums.EProductStatus;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ValidationException;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.hibernate.exception.ConstraintViolationException;

public class ProductAdminService {
    private final ProductDAO productDao = new ProductDAO();
    private final ProductVariantDAO variantDao = new ProductVariantDAO();
    private final BrandDAO brandDao = new BrandDAO();
    private final CategoryDAO categoryDao = new CategoryDAO();
    private final SkinTypeDAO skinTypeDao = new SkinTypeDAO();
    private final AttributeDAO attributeDao = new AttributeDAO();
    private final InventoryDAO inventoryDao = new InventoryDAO();

    public List<ProductAdminDTO> searchProducts(ProductFilterDTO filter, EProductStatus status) {
        return TransactionUtil.execute(em -> {
            List<ProductEntity> products = productDao.searchForAdmin(em, filter, status);
            List<Long> ids = products.stream().map(ProductEntity::getId).toList();
            Map<Long, Long> variantCounts = variantDao.countByProductIds(em, ids);
            return products.stream()
                    .map(p -> ProductAdminDTO.forList(p, variantCounts.getOrDefault(p.getId(), 0L)))
                    .toList();
        });
    }

    public ProductAdminDTO getProductForEdit(Long id) {
        return TransactionUtil.execute(em -> {
            ProductEntity product = productDao.requireByIdWithDetails(em, id);
            List<ProductVariantEntity> variants = variantDao.findByProductId(em, id);
            List<VariantAdminDTO> variantDtos = mapVariants(em, variants);
            return ProductAdminDTO.forEdit(product, variantDtos);
        });
    }

    public Long createProduct(ProductFormDTO form) {
        try {
            return TransactionUtil.execute(em -> {
                if (productDao.existsBySlug(em, form.slug())) {
                    throw duplicateField("slug", "Slug sản phẩm đã tồn tại");
                }
                BrandEntity brand = requireBrand(em, form.brandId());
                CategoryEntity category = requireCategory(em, form.categoryId());
                List<SkinTypeEntity> skinTypes = resolveSkinTypes(em, form.skinTypeIds());

                ProductEntity product = new ProductEntity(
                        form.name(),
                        form.slug(),
                        brand,
                        category,
                        form.description(),
                        form.ingredients(),
                        form.usageGuide(),
                        form.status());
                product.replaceSkinTypes(skinTypes);
                productDao.create(em, product);
                em.flush();
                return product.getId();
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw duplicateField("slug", "Slug sản phẩm đã tồn tại");
            }
            throw failure;
        }
    }

    public void updateProduct(Long id, ProductFormDTO form) {
        try {
            TransactionUtil.execute(em -> {
                ProductEntity product = productDao.requireByIdWithDetails(em, id);
                if (form.version() == null || product.getVersion() != form.version()) {
                    throw new BusinessException("Sản phẩm đã được người khác cập nhật, vui lòng tải lại");
                }
                if (productDao.existsBySlugExcludingId(em, form.slug(), id)) {
                    throw duplicateField("slug", "Slug sản phẩm đã tồn tại");
                }
                BrandEntity brand = requireBrand(em, form.brandId());
                CategoryEntity category = requireCategory(em, form.categoryId());
                List<SkinTypeEntity> skinTypes = resolveSkinTypes(em, form.skinTypeIds());

                product.update(
                        form.name(),
                        form.slug(),
                        brand,
                        category,
                        form.description(),
                        form.ingredients(),
                        form.usageGuide(),
                        form.status());
                product.replaceSkinTypes(skinTypes);
                return null;
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw duplicateField("slug", "Slug sản phẩm đã tồn tại");
            }
            throw failure;
        }
    }

    public void changeProductStatus(Long id, EProductStatus status) {
        TransactionUtil.execute(em -> {
            ProductEntity product = productDao.requireById(em, id);
            product.changeStatus(status);
            return null;
        });
    }

    public VariantAdminDTO getVariantForEdit(Long variantId) {
        return TransactionUtil.execute(em -> {
            ProductVariantEntity variant = variantDao.requireByIdWithProduct(em, variantId);
            return mapVariants(em, List.of(variant)).getFirst();
        });
    }

    public Long createVariant(VariantFormDTO form) {
        if (form.minThreshold() == null || form.minThreshold() < 0) {
            throw new ValidationException(Map.of("minThreshold", "Ngưỡng cảnh báo tồn kho phải từ 0 trở lên"));
        }
        try {
            return TransactionUtil.execute(em -> {
                ProductEntity product = productDao.requireById(em, form.productId());
                if (variantDao.existsBySku(em, form.sku())) {
                    throw duplicateField("sku", "Mã SKU đã tồn tại");
                }
                List<ProductAttributeValueEntity> attrValues = validateAndResolveAttributes(
                        em,
                        product.getId(),
                        null,
                        form.attributeValueIds());

                ProductVariantEntity variant = new ProductVariantEntity(
                        product,
                        form.sku(),
                        form.variantName(),
                        form.price());
                if (!form.isActive()) {
                    variant.update(form.variantName(), form.price(), false);
                }
                variantDao.create(em, variant);
                em.flush();

                // Hợp đồng V01: luôn tạo InventoryEntity trong cùng transaction
                inventoryDao.create(em, variant, form.minThreshold());
                saveVariantAttributes(em, variant, attrValues);
                return variant.getId();
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw duplicateField("sku", "Mã SKU đã tồn tại");
            }
            throw failure;
        }
    }

    public void updateVariant(Long variantId, VariantFormDTO form) {
        TransactionUtil.execute(em -> {
            ProductVariantEntity variant = variantDao.requireByIdWithProduct(em, variantId);
            if (form.version() == null || variant.getVersion() != form.version()) {
                throw new BusinessException("Biến thể đã được người khác cập nhật, vui lòng tải lại");
            }
            List<ProductAttributeValueEntity> attrValues = validateAndResolveAttributes(
                    em,
                    variant.getProduct().getId(),
                    variantId,
                    form.attributeValueIds());

            variant.update(form.variantName(), form.price(), form.isActive());
            variantDao.deleteAttributesByVariantId(em, variantId);
            saveVariantAttributes(em, variant, attrValues);
            return null;
        });
    }

    private List<ProductAttributeValueEntity> validateAndResolveAttributes(
            EntityManager em,
            Long productId,
            Long excludeVariantId,
            Set<Long> attributeValueIds) {
        if (attributeValueIds == null || attributeValueIds.isEmpty()) {
            return List.of();
        }
        List<ProductAttributeValueEntity> values = attributeDao.findValuesByIds(em, attributeValueIds);
        if (values.size() != attributeValueIds.size()) {
            throw new ValidationException(Map.of("attributeValueIds", "Có giá trị thuộc tính không tồn tại"));
        }
        // Luật 1: mỗi thuộc tính tối đa 1 giá trị
        Set<Long> seenAttributeIds = new HashSet<>();
        for (ProductAttributeValueEntity value : values) {
            if (!seenAttributeIds.add(value.getAttribute().getId())) {
                throw new ValidationException(
                        Map.of("attributeValueIds", "Mỗi thuộc tính chỉ được chọn một giá trị"));
            }
        }
        // Luật 2: không trùng tổ hợp thuộc tính với biến thể khác của cùng sản phẩm
        Map<Long, Set<Long>> existingSets = variantDao.findAttributeValueSetsByProductId(
                em,
                productId,
                excludeVariantId);
        if (existingSets.containsValue(attributeValueIds)) {
            throw new ValidationException(
                    Map.of("attributeValueIds", "Tổ hợp thuộc tính này đã tồn tại ở biến thể khác"));
        }
        return values;
    }

    private void saveVariantAttributes(
            EntityManager em,
            ProductVariantEntity variant,
            List<ProductAttributeValueEntity> values) {
        for (ProductAttributeValueEntity value : values) {
            variantDao.addAttribute(em, new ProductVariantAttributeEntity(variant, value));
        }
    }

    private List<VariantAdminDTO> mapVariants(EntityManager em, List<ProductVariantEntity> variants) {
        if (variants.isEmpty()) {
            return List.of();
        }
        List<Long> variantIds = variants.stream().map(ProductVariantEntity::getId).toList();
        List<ProductVariantAttributeEntity> links = variantDao.findAttributesByVariantIds(em, variantIds);
        Map<Long, List<ProductVariantAttributeEntity>> linksByVariantId = new HashMap<>();
        for (ProductVariantAttributeEntity link : links) {
            linksByVariantId
                    .computeIfAbsent(link.getVariant().getId(), key -> new java.util.ArrayList<>())
                    .add(link);
        }
        return variants.stream().map(variant -> {
            InventoryEntity inv = inventoryDao.findByVariantId(em, variant.getId()).orElse(null);
            int stock = inv == null ? 0 : inv.getQuantity();
            int threshold = inv == null ? 0 : inv.getMinThreshold();
            return VariantAdminDTO.from(
                    variant,
                    stock,
                    threshold,
                    linksByVariantId.getOrDefault(variant.getId(), List.of()));
        }).toList();
    }

    public List<BrandDTO> findAllBrands() {
        return TransactionUtil.execute(em -> brandDao.findAll(em).stream().map(BrandDTO::from).toList());
    }

    public List<CategoryDTO> findAllCategories() {
        return TransactionUtil.execute(em -> categoryDao.findAll(em).stream().map(CategoryDTO::from).toList());
    }

    public List<SkinTypeDTO> findAllSkinTypes() {
        return TransactionUtil.execute(em -> skinTypeDao.findAll(em).stream().map(SkinTypeDTO::from).toList());
    }

    public List<AttributeDTO> findAllAttributes() {
        return TransactionUtil.execute(em -> {
            List<ProductAttributeEntity> attributes = attributeDao.findAllAttributes(em);
            List<ProductAttributeValueEntity> allValues = attributeDao.findAllValuesWithAttribute(em);
            Map<Long, List<ProductAttributeValueEntity>> valuesByAttrId = new HashMap<>();
            for (ProductAttributeValueEntity value : allValues) {
                valuesByAttrId
                    .computeIfAbsent(value.getAttribute().getId(), key -> new java.util.ArrayList<>())
                    .add(value);
            }
            return attributes.stream()
                .map(attr -> AttributeDTO.from(attr, valuesByAttrId.getOrDefault(attr.getId(), List.of())))
                .toList();
        });
    }

    public ProductAdminDTO getProductSummary(Long productId) {
        return TransactionUtil.execute(em -> {
            ProductEntity product = productDao.requireByIdWithDetails(em, productId);
            return ProductAdminDTO.forList(product, 0L);
        });
    }

    // --- Quản lý ảnh sản phẩm & biến thể (P05) ---

    public List<ImageDTO> findImagesByProduct(Long productId) {
        return TransactionUtil.execute(em -> {
            productDao.requireById(em, productId);
            return productDao.findImagesByProductId(em, productId).stream()
                .map(ImageDTO::from)
                .toList();
        });
    }

    public Long addProductImage(ProductImageFormDTO form) {
        return TransactionUtil.execute(em -> {
            ProductEntity product = productDao.lockById(em, form.getProductId());
            ProductVariantEntity variant = null;
            if (form.getVariantId() != null) {
                variant = variantDao.findByIdWithProduct(em, form.getVariantId())
                    .orElseThrow(() -> new ValidationException(Map.of("variantId", "Biến thể không tồn tại")));
                if (!variant.getProduct().getId().equals(product.getId())) {
                    throw new ValidationException(Map.of("variantId", "Biến thể không thuộc sản phẩm này"));
                }
            }

            List<ProductImageEntity> group = productDao.findImagesByGroup(em, product.getId(), form.getVariantId());
            boolean shouldBePrimary = form.isPrimary() || group.stream().noneMatch(ProductImageEntity::isPrimary);
            if (shouldBePrimary) {
                for (ProductImageEntity existing : group) {
                    existing.markPrimary(false);
                }
            }

            ProductImageEntity image = new ProductImageEntity(
                product,
                variant,
                form.getUrl(),
                shouldBePrimary,
                form.getSortOrder()
            );
            productDao.createImage(em, image);
            em.flush();
            return image.getId();
        });
    }

    public Long setPrimaryImage(Long imageId) {
        return TransactionUtil.execute(em -> {
            ProductImageEntity target = productDao.requireImageById(em, imageId);
            Long productId = target.getProduct().getId();
            Long variantId = target.getVariant() == null ? null : target.getVariant().getId();
            productDao.lockById(em, productId);

            List<ProductImageEntity> group = productDao.findImagesByGroup(em, productId, variantId);
            for (ProductImageEntity img : group) {
                img.markPrimary(img.getId().equals(target.getId()));
            }
            return productId;
        });
    }

    public Long updateImageSortOrder(Long imageId, int sortOrder) {
        if (sortOrder < 0) {
            throw new BusinessException("Thứ tự hiển thị phải từ 0 trở lên");
        }
        return TransactionUtil.execute(em -> {
            ProductImageEntity image = productDao.requireImageById(em, imageId);
            image.changeSortOrder(sortOrder);
            return image.getProduct().getId();
        });
    }

    public Long deleteProductImage(Long imageId) {
        return TransactionUtil.execute(em -> {
            ProductImageEntity target = productDao.requireImageById(em, imageId);
            Long productId = target.getProduct().getId();
            Long variantId = target.getVariant() == null ? null : target.getVariant().getId();
            boolean wasPrimary = target.isPrimary();
            productDao.lockById(em, productId);

            productDao.deleteImage(em, target);
            em.flush();

            if (wasPrimary) {
                List<ProductImageEntity> remaining = productDao.findImagesByGroup(em, productId, variantId);
                if (!remaining.isEmpty() && remaining.stream().noneMatch(ProductImageEntity::isPrimary)) {
                    remaining.getFirst().markPrimary(true);
                }
            }
            return productId;
        });
    }

    private BrandEntity requireBrand(EntityManager em, Long brandId) {
        return brandDao.findById(em, brandId)
                .orElseThrow(() -> new ValidationException(Map.of("brandId", "Thương hiệu không tồn tại")));
    }

    private CategoryEntity requireCategory(EntityManager em, Long categoryId) {
        return categoryDao.findById(em, categoryId)
                .orElseThrow(() -> new ValidationException(Map.of("categoryId", "Danh mục không tồn tại")));
    }

    private List<SkinTypeEntity> resolveSkinTypes(EntityManager em, Set<Long> skinTypeIds) {
        if (skinTypeIds == null || skinTypeIds.isEmpty()) {
            return List.of();
        }
        List<SkinTypeEntity> found = skinTypeDao.findByIds(em, skinTypeIds);
        if (found.size() != skinTypeIds.size()) {
            throw new ValidationException(Map.of("skinTypeIds", "Có loại da không tồn tại"));
        }
        return found;
    }

    private static ValidationException duplicateField(String field, String message) {
        return new ValidationException(Map.of(field, message));
    }

    private static boolean isConstraintViolation(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException) {
                return true;
            }
        }
        return false;
    }
}
