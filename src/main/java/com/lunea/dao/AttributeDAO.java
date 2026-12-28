package com.lunea.dao;

import com.lunea.entity.ProductAttributeEntity;
import com.lunea.entity.ProductAttributeValueEntity;
import com.lunea.exception.NotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class AttributeDAO {
    // --- ProductAttributeEntity ---

    public List<ProductAttributeEntity> findAllAttributes(EntityManager em) {
        return em.createQuery(
                "SELECT a FROM ProductAttributeEntity a ORDER BY a.name ASC",
                ProductAttributeEntity.class)
                .getResultList();
    }

    public Optional<ProductAttributeEntity> findAttributeById(EntityManager em, Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(ProductAttributeEntity.class, id));
    }

    public ProductAttributeEntity requireAttributeById(EntityManager em, Long id) {
        return findAttributeById(em, id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy thuộc tính"));
    }

    public ProductAttributeEntity lockAttributeById(EntityManager em, Long id) {
        ProductAttributeEntity attribute = em.find(ProductAttributeEntity.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (attribute == null) {
            throw new NotFoundException("Không tìm thấy thuộc tính");
        }
        return attribute;
    }

    public boolean existsAttributeByName(EntityManager em, String name) {
        Long count = em.createQuery(
                "SELECT COUNT(a.id) FROM ProductAttributeEntity a WHERE LOWER(a.name) = :name",
                Long.class)
                .setParameter("name", normalize(name))
                .getSingleResult();
        return count > 0;
    }

    public boolean existsAttributeByNameExcludingId(EntityManager em, String name, Long excludeId) {
        Long count = em.createQuery(
                "SELECT COUNT(a.id) FROM ProductAttributeEntity a "
                        + "WHERE LOWER(a.name) = :name AND a.id <> :excludeId",
                Long.class)
                .setParameter("name", normalize(name))
                .setParameter("excludeId", excludeId)
                .getSingleResult();
        return count > 0;
    }

    public boolean hasValues(EntityManager em, Long attributeId) {
        Long count = em.createQuery(
                "SELECT COUNT(v.id) FROM ProductAttributeValueEntity v WHERE v.attribute.id = :attributeId",
                Long.class)
                .setParameter("attributeId", attributeId)
                .getSingleResult();
        return count > 0;
    }

    public void createAttribute(EntityManager em, ProductAttributeEntity attribute) {
        em.persist(attribute);
    }

    public void deleteAttribute(EntityManager em, ProductAttributeEntity attribute) {
        em.remove(attribute);
    }

    // --- ProductAttributeValueEntity ---

    public List<ProductAttributeValueEntity> findAllValuesWithAttribute(EntityManager em) {
        return em.createQuery(
                "SELECT v FROM ProductAttributeValueEntity v "
                        + "JOIN FETCH v.attribute "
                        + "ORDER BY v.attribute.name ASC, v.value ASC",
                ProductAttributeValueEntity.class)
                .getResultList();
    }

    public List<ProductAttributeValueEntity> findValuesByAttributeId(EntityManager em, Long attributeId) {
        if (attributeId == null) {
            return List.of();
        }
        return em.createQuery(
                "SELECT v FROM ProductAttributeValueEntity v "
                        + "WHERE v.attribute.id = :attributeId "
                        + "ORDER BY v.value ASC",
                ProductAttributeValueEntity.class)
                .setParameter("attributeId", attributeId)
                .getResultList();
    }

    public Optional<ProductAttributeValueEntity> findValueById(EntityManager em, Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(ProductAttributeValueEntity.class, id));
    }

    public ProductAttributeValueEntity requireValueById(EntityManager em, Long id) {
        return findValueById(em, id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy giá trị thuộc tính"));
    }

    /**
     * Dùng trong ProductAdminService (P03) để kiểm tra và gắn thuộc tính cho biến
     * thể.
     */
    public List<ProductAttributeValueEntity> findValuesByIds(EntityManager em, Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return em.createQuery(
                "SELECT v FROM ProductAttributeValueEntity v "
                        + "JOIN FETCH v.attribute "
                        + "WHERE v.id IN :ids "
                        + "ORDER BY v.attribute.name ASC, v.value ASC",
                ProductAttributeValueEntity.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    public boolean existsValue(EntityManager em, Long attributeId, String value) {
        Long count = em.createQuery(
                "SELECT COUNT(v.id) FROM ProductAttributeValueEntity v "
                        + "WHERE v.attribute.id = :attributeId AND LOWER(v.value) = :value",
                Long.class)
                .setParameter("attributeId", attributeId)
                .setParameter("value", normalize(value))
                .getSingleResult();
        return count > 0;
    }

    public boolean isValueUsedByVariant(EntityManager em, Long valueId) {
        Long count = em.createQuery(
                "SELECT COUNT(pva.id) FROM ProductVariantAttributeEntity pva "
                        + "WHERE pva.attributeValue.id = :valueId",
                Long.class)
                .setParameter("valueId", valueId)
                .getSingleResult();
        return count > 0;
    }

    public void createValue(EntityManager em, ProductAttributeValueEntity value) {
        em.persist(value);
    }

    public void deleteValue(EntityManager em, ProductAttributeValueEntity value) {
        em.remove(value);
    }

    private static String normalize(String text) {
        return text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
    }
}
