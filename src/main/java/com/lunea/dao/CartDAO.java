package com.lunea.dao;

import com.lunea.config.JpaConfig;
import com.lunea.dto.CartLineDTO;
import com.lunea.entity.CartEntity;
import com.lunea.entity.CartItemEntity;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.InventoryEntity;
import com.lunea.entity.ProductImageEntity;
import com.lunea.entity.ProductVariantEntity;
import com.lunea.entity.enums.EProductStatus;
import com.lunea.exception.ForbiddenException;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class CartDAO {
    public long countCustomerQuantity(long customerId) {
        try (EntityManager em = JpaConfig.createEntityManager()) {
            return em.createQuery("""
                    SELECT coalesce(sum(i.quantity), 0) FROM CartItemEntity i
                    WHERE i.cart.customer.id = :customerId
                    """, Long.class).setParameter("customerId", customerId).getSingleResult();
        }
    }

    public int availableQuantity(EntityManager em, long variantId, String productSlug) {
        return em.createQuery("""
                SELECT coalesce(i.quantity, 0) FROM ProductVariantEntity v
                LEFT JOIN InventoryEntity i ON i.variant = v
                WHERE v.id = :id AND v.isActive = true AND v.product.status = :active
                AND (:slug IS NULL OR v.product.slug = :slug)
                """, Integer.class).setParameter("id", variantId).setParameter("active", EProductStatus.ACTIVE)
                .setParameter("slug", productSlug).getResultList().stream().findFirst().orElse(0);
    }

    public List<CartLineDTO> findGuestLines(Map<Long, Integer> cart) {
        if (cart.isEmpty()) {
            return List.of();
        }
        return TransactionUtil.readSnapshot(em -> {
            TypedQuery<ProductVariantEntity> query = em.createQuery("""
                    SELECT v FROM ProductVariantEntity v JOIN FETCH v.product
                    WHERE v.id IN :variantIds
                    """, ProductVariantEntity.class);
            query.setParameter("variantIds", cart.keySet());

            Map<Long, ProductVariantEntity> variants = new HashMap<>();
            for (ProductVariantEntity variant : query.getResultList()) {
                variants.put(variant.getId(), variant);
            }
            return buildLines(em, cart, Map.of(), variants);
        });
    }

    public List<CartLineDTO> findCustomerLines(long customerId) {
        return TransactionUtil.readSnapshot(em -> {
            CustomerEntity customer = em.find(CustomerEntity.class, customerId);
            if (customer == null || !customer.isActive()) {
                throw new ForbiddenException();
            }

            TypedQuery<CartItemEntity> query = em.createQuery("""
                    SELECT i FROM CartItemEntity i
                    JOIN FETCH i.variant v JOIN FETCH v.product
                    WHERE i.cart.customer.id = :customerId
                    """, CartItemEntity.class);
            query.setParameter("customerId", customerId);

            Map<Long, Integer> quantities = new HashMap<>();
            Map<Long, Long> itemIds = new HashMap<>();
            Map<Long, ProductVariantEntity> variants = new HashMap<>();
            for (CartItemEntity item : query.getResultList()) {
                ProductVariantEntity variant = item.getVariant();
                quantities.put(variant.getId(), item.getQuantity());
                itemIds.put(variant.getId(), item.getId());
                variants.put(variant.getId(), variant);
            }
            return buildLines(em, quantities, itemIds, variants);
        });
    }

    private List<CartLineDTO> buildLines(EntityManager em, Map<Long, Integer> quantities, Map<Long, Long> itemIds,
                                        Map<Long, ProductVariantEntity> variants) {
        Map<Long, Integer> stock = findStock(em, variants.keySet());
        Map<Long, String> imageUrls = findImageUrls(em, variants);
        List<Long> variantIds = new ArrayList<>(quantities.keySet());
        variantIds.sort(Long::compareTo);

        List<CartLineDTO> lines = new ArrayList<>();
        for (Long variantId : variantIds) {
            ProductVariantEntity variant = variants.get(variantId);
            int quantity = quantities.get(variantId);
            Long itemId = itemIds.get(variantId);
            if (variant == null) {
                lines.add(new CartLineDTO(itemId, variantId, null, null, null, null, quantity, 0, false));
            } else {
                lines.add(new CartLineDTO(itemId, variantId, variant.getProduct().getName(), variant.getVariantName(),
                        imageUrls.get(variantId), variant.getPrice(), quantity, stock.getOrDefault(variantId, 0),
                        variant.isSellable()));
            }
        }
        return lines;
    }

    private Map<Long, Integer> findStock(EntityManager em, Set<Long> variantIds) {
        if (variantIds.isEmpty()) {
            return Map.of();
        }
        TypedQuery<InventoryEntity> query = em.createQuery("""
                SELECT i FROM InventoryEntity i JOIN FETCH i.variant v WHERE v.id IN :variantIds
                """, InventoryEntity.class);
        query.setParameter("variantIds", variantIds);
        Map<Long, Integer> stock = new HashMap<>();
        for (InventoryEntity inventory : query.getResultList()) {
            stock.put(inventory.getVariant().getId(), inventory.getQuantity());
        }
        return stock;
    }

    private Map<Long, String> findImageUrls(EntityManager em, Map<Long, ProductVariantEntity> variants) {
        if (variants.isEmpty()) {
            return Map.of();
        }
        Set<Long> productIds = new HashSet<>();
        for (ProductVariantEntity variant : variants.values()) {
            productIds.add(variant.getProduct().getId());
        }
        TypedQuery<ProductImageEntity> query = em.createQuery("""
                SELECT i FROM ProductImageEntity i
                JOIN FETCH i.product LEFT JOIN FETCH i.variant v
                WHERE v.id IN :variantIds OR (i.variant IS NULL AND i.product.id IN :productIds)
                ORDER BY i.isPrimary DESC, i.sortOrder, i.id
                """, ProductImageEntity.class);
        query.setParameter("variantIds", variants.keySet());
        query.setParameter("productIds", productIds);

        Map<Long, String> productImages = new HashMap<>();
        Map<Long, String> variantImages = new HashMap<>();
        for (ProductImageEntity image : query.getResultList()) {
            Long productId = image.getProduct().getId();
            ProductVariantEntity variant = image.getVariant();
            if (variant == null) {
                productImages.putIfAbsent(productId, image.getUrl());
            } else if (productId.equals(variant.getProduct().getId())) {
                variantImages.putIfAbsent(variant.getId(), image.getUrl());
            }
        }
        for (ProductVariantEntity variant : variants.values()) {
            variantImages.putIfAbsent(variant.getId(), productImages.get(variant.getProduct().getId()));
        }
        return variantImages;
    }

    public boolean isVariantSellable(long variantId) {
        EntityManager em = JpaConfig.getEntityManagerFactory().createEntityManager();
        try {
            return isVariantSellable(em, variantId);
        } finally {
            em.close();
        }
    }

    public boolean isVariantSellable(EntityManager em, long variantId) {
        TypedQuery<Long> query = em.createQuery("""
                SELECT COUNT(v) FROM ProductVariantEntity v
                WHERE v.id = :variantId AND v.isActive = true AND v.product.status = :status
                """, Long.class);
        query.setParameter("variantId", variantId);
        query.setParameter("status", EProductStatus.ACTIVE);
        return query.getSingleResult() > 0;
    }

    public CustomerEntity lockCustomer(EntityManager em, long customerId) {
        return em.find(CustomerEntity.class, customerId, LockModeType.PESSIMISTIC_WRITE);
    }

    public Optional<CartEntity> lockByCustomer(EntityManager em, long customerId) {
        TypedQuery<CartEntity> query = em.createQuery(
                "SELECT c FROM CartEntity c WHERE c.customer.id = :customerId", CartEntity.class);
        query.setParameter("customerId", customerId);
        query.setLockMode(LockModeType.PESSIMISTIC_WRITE);
        try {
            return Optional.of(query.getSingleResult());
        } catch (NoResultException failure) {
            return Optional.empty();
        }
    }
}
