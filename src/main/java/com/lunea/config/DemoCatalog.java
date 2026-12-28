package com.lunea.config;

import com.lunea.entity.BrandEntity;
import com.lunea.entity.CategoryEntity;
import com.lunea.entity.ProductAttributeEntity;
import com.lunea.entity.ProductAttributeValueEntity;
import com.lunea.entity.ProductEntity;
import com.lunea.entity.ProductImageEntity;
import com.lunea.entity.ProductVariantAttributeEntity;
import com.lunea.entity.ProductVariantEntity;
import com.lunea.entity.enums.EProductStatus;
import jakarta.persistence.EntityManager;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

final class DemoCatalog {
    private static final String IMAGE_DIRECTORY = "/assets/images/demo/";

    List<ProductVariantEntity> seed(EntityManager em) {
        Map<String, BrandEntity> brands = Map.of(
            "cerave", brand(em, "CeraVe", "Hoa Kỳ"),
            "cocoon", brand(em, "Cocoon", "Việt Nam"),
            "bioderma", brand(em, "Bioderma", "Pháp"),
            "larocheposay", brand(em, "La Roche-Posay", "Pháp"),
            "eucerin", brand(em, "Eucerin", "Đức"),
            "ordinary", brand(em, "The Ordinary", "Canada")
        );
        Map<String, CategoryEntity> categories = Map.of(
            "cleanser", category(em, "Sữa rửa mặt", "sua-rua-mat"),
            "moisturizer", category(em, "Dưỡng ẩm", "duong-am"),
            "serum", category(em, "Tinh chất và toner", "tinh-chat-va-toner"),
            "sunscreen", category(em, "Chống nắng", "chong-nang"),
            "remover", category(em, "Tẩy trang", "tay-trang"),
            "body", category(em, "Chăm sóc cơ thể", "cham-soc-co-the")
        );
        ProductAttributeEntity attribute = em.createQuery(
                "SELECT a FROM ProductAttributeEntity a WHERE a.name = :name", ProductAttributeEntity.class)
            .setParameter("name", "Quy cách").getResultStream().findFirst()
            .orElseGet(() -> persist(em, new ProductAttributeEntity("Quy cách")));
        Map<String, ProductAttributeValueEntity> sizes = new HashMap<>();
        for (var value : em.createQuery("""
            SELECT v FROM ProductAttributeValueEntity v WHERE v.attribute = :attribute
            """, ProductAttributeValueEntity.class).setParameter("attribute", attribute).getResultList()) {
            sizes.put(value.getValue(), value);
        }

        List<ProductVariantEntity> variants = new ArrayList<>();
        for (String row : catalogRows()) {
            String[] fields = row.split("\\|", -1);
            if (fields.length != 5) {
                throw new IllegalStateException("Dòng danh mục demo không hợp lệ: " + row);
            }
            BrandEntity brand = Objects.requireNonNull(brands.get(fields[0]), "Thương hiệu demo không hợp lệ");
            CategoryEntity category = Objects.requireNonNull(categories.get(fields[2]), "Danh mục demo không hợp lệ");
            String slug = "demo-" + fields[0] + "-" + fields[1];
            var product = persist(em, new ProductEntity(brand.getName() + " " + fields[3], slug, brand, category,
                category.getName() + " của " + brand.getName() + ". Ảnh minh họa, giá dùng cho bản demo.",
                null, null, EProductStatus.ACTIVE));
            persist(em, new ProductImageEntity(product, null, IMAGE_DIRECTORY + fields[2] + ".jpg", true, 0));

            int index = 1;
            for (String entry : fields[4].split(";")) {
                String[] pack = entry.split(":", -1);
                String sku = slug.toUpperCase(Locale.ROOT) + "-" + index++;
                var variant = persist(em, new ProductVariantEntity(product, sku, pack[0], new BigDecimal(pack[1])));
                var size = sizes.computeIfAbsent(pack[0],
                    name -> persist(em, new ProductAttributeValueEntity(attribute, name)));
                persist(em, new ProductVariantAttributeEntity(variant, size));
                variants.add(variant);
            }
        }
        return variants;
    }

    private static List<String> catalogRows() {
        var input = Objects.requireNonNull(DemoCatalog.class.getResourceAsStream("/demo/catalog.txt"),
            "Thiếu nguồn danh mục demo");
        try (var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            return reader.lines().filter(line -> !line.isBlank() && !line.startsWith("#")).toList();
        } catch (IOException failure) {
            throw new UncheckedIOException("Không đọc được danh mục demo", failure);
        }
    }

    private static BrandEntity brand(EntityManager em, String name, String origin) {
        return em.createQuery("SELECT b FROM BrandEntity b WHERE b.name = :name", BrandEntity.class)
            .setParameter("name", name).getResultStream().findFirst()
            .orElseGet(() -> persist(em, new BrandEntity(name, origin, null, null)));
    }

    private static CategoryEntity category(EntityManager em, String name, String slug) {
        return em.createQuery("SELECT c FROM CategoryEntity c WHERE c.slug = :slug", CategoryEntity.class)
            .setParameter("slug", slug).getResultStream().findFirst()
            .orElseGet(() -> persist(em, new CategoryEntity(name, slug, null, null)));
    }

    private static <T> T persist(EntityManager em, T entity) {
        em.persist(entity);
        return entity;
    }
}
