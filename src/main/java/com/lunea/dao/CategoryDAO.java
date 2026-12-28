package com.lunea.dao;

import com.lunea.entity.CategoryEntity;
import com.lunea.exception.NotFoundException;
import jakarta.persistence.EntityManager;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.hibernate.Session;

public class CategoryDAO {
    public void lockHierarchyForUpdate(EntityManager em) {
        // Khóa đến khi transaction kết thúc để các lần đổi cha đọc cây theo thứ tự.
        em.unwrap(Session.class).doWork(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "LOCK TABLE categories IN SHARE ROW EXCLUSIVE MODE")) {
                statement.execute();
            }
        });
    }

    public List<CategoryEntity> findAll(EntityManager em) {
        return em.createQuery(
                "SELECT c FROM CategoryEntity c LEFT JOIN FETCH c.parent ORDER BY c.name ASC", CategoryEntity.class)
                .getResultList();
    }

    public List<CategoryEntity> findRoots(EntityManager em) {
        return em.createQuery(
                "SELECT c FROM CategoryEntity c WHERE c.parent IS NULL ORDER BY c.name ASC", CategoryEntity.class)
                .getResultList();
    }

    public Optional<CategoryEntity> findById(EntityManager em, Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(CategoryEntity.class, id));
    }

    public CategoryEntity requireById(EntityManager em, Long id) {
        return findById(em, id).orElseThrow(() -> new NotFoundException("Không tìm thấy danh mục"));
    }

    public Optional<CategoryEntity> findByIdWithParent(EntityManager em, Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return em.createQuery(
                "SELECT c FROM CategoryEntity c LEFT JOIN FETCH c.parent WHERE c.id = :id",
                CategoryEntity.class
            )
                .setParameter("id", id)
                .getResultList()
                .stream()
                .findFirst();
    }

    public boolean existsBySlug(EntityManager em, String slug) {
        Long count = em.createQuery(
                "SELECT COUNT(c.id) FROM CategoryEntity c WHERE LOWER(c.slug) = :slug",
                Long.class
            )
            .setParameter("slug", slug.trim().toLowerCase(Locale.ROOT))
            .getSingleResult();
        return count > 0;
    }

    public boolean existsBySlugExcludingId(EntityManager em, String slug, Long excludeId) {
        Long count = em.createQuery(
                "SELECT COUNT(c.id) FROM CategoryEntity c "
                    + "WHERE LOWER(c.slug) = :slug AND c.id <> :excludeId",
                Long.class
            )
            .setParameter("slug", slug.trim().toLowerCase(Locale.ROOT))
            .setParameter("excludeId", excludeId)
            .getSingleResult();
        return count > 0;
    }

    public boolean hasChildren(EntityManager em, Long categoryId) {
        Long count = em.createQuery(
                "SELECT COUNT(c.id) FROM CategoryEntity c WHERE c.parent.id = :categoryId", Long.class)
                .setParameter("categoryId", categoryId)
                .getSingleResult();
        return count > 0;
    }

    public boolean hasProducts(EntityManager em, Long categoryId) {
        Long count = em.createQuery(
                "SELECT COUNT(p.id) FROM ProductEntity p WHERE p.category.id = :categoryId", Long.class)
                .setParameter("categoryId", categoryId)
                .getSingleResult();
        return count > 0;
    }

    public void create(EntityManager em, CategoryEntity category) {
        em.persist(category);
    }

    public void delete(EntityManager em, CategoryEntity category) {
        em.remove(category);
    }
}
