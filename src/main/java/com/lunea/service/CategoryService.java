package com.lunea.service;

import com.lunea.dao.CategoryDAO;
import com.lunea.dto.CategoryDTO;
import com.lunea.dto.CategoryFormDTO;
import com.lunea.entity.CategoryEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.hibernate.exception.ConstraintViolationException;

public class CategoryService {
    private final CategoryDAO categoryDao = new CategoryDAO();

    public List<CategoryDTO> findAll() {
        return TransactionUtil.execute(em ->
            categoryDao.findAll(em).stream()
                .map(CategoryDTO::from)
                .toList()
        );
    }

    public CategoryDTO getById(Long id) {
        return TransactionUtil.execute(em -> {
            CategoryEntity category = categoryDao.findByIdWithParent(em, id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy danh mục"));
            return CategoryDTO.from(category);
        });
    }

    public Long create(CategoryFormDTO form) {
        try {
            return TransactionUtil.execute(em -> {
                if (categoryDao.existsBySlug(em, form.slug())) {
                    throw duplicateSlugError();
                }
                CategoryEntity parent = resolveParent(em, null, form.parentId());
                CategoryEntity category = new CategoryEntity(
                    form.name(),
                    form.slug(),
                    form.description(),
                    parent
                );
                categoryDao.create(em, category);
                em.flush();
                return category.getId();
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw duplicateSlugError();
            }
            throw failure;
        }
    }

    public void update(Long id, CategoryFormDTO form) {
        try {
            TransactionUtil.execute(em -> {
                categoryDao.lockHierarchyForUpdate(em);
                CategoryEntity category = categoryDao.requireById(em, id);
                if (categoryDao.existsBySlugExcludingId(em, form.slug(), id)) {
                    throw duplicateSlugError();
                }
                CategoryEntity parent = resolveParent(em, id, form.parentId());
                category.update(form.name(), form.slug(), form.description(), parent);
                return null;
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw duplicateSlugError();
            }
            throw failure;
        }
    }

    public void delete(Long id) {
        try {
            TransactionUtil.execute(em -> {
                CategoryEntity category = categoryDao.requireById(em, id);
                if (categoryDao.hasChildren(em, id)) {
                    throw new BusinessException("Không thể xóa danh mục đang có danh mục con");
                }
                if (categoryDao.hasProducts(em, id)) {
                    throw new BusinessException("Không thể xóa danh mục đang có sản phẩm");
                }
                categoryDao.delete(em, category);
                return null;
            });
        } catch (RuntimeException failure) {
            if (isConstraintViolation(failure)) {
                throw new BusinessException("Không thể xóa danh mục đang được sử dụng");
            }
            throw failure;
        }
    }

    /** Kiểm tra danh mục cha tồn tại và không tạo vòng lặp cha–con (self hoặc descendant). */
    private CategoryEntity resolveParent(EntityManager em, Long selfId, Long parentId) {
        if (parentId == null) {
            return null;
        }
        if (selfId != null && selfId.equals(parentId)) {
            throw new ValidationException(Map.of("parentId", "Danh mục không thể là cha của chính nó"));
        }
        CategoryEntity parent = categoryDao.findById(em, parentId)
            .orElseThrow(() -> new ValidationException(Map.of("parentId", "Danh mục cha không tồn tại")));
        if (selfId != null) {
            Set<Long> visited = new HashSet<>();
            for (CategoryEntity ancestor = parent; ancestor != null; ancestor = ancestor.getParent()) {
                if (!visited.add(ancestor.getId()) || selfId.equals(ancestor.getId())) {
                    throw new ValidationException(
                        Map.of("parentId", "Không thể chọn danh mục con cháu làm danh mục cha")
                    );
                }
            }
        }
        return parent;
    }

    private static ValidationException duplicateSlugError() {
        return new ValidationException(Map.of("slug", "Slug danh mục đã tồn tại"));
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
