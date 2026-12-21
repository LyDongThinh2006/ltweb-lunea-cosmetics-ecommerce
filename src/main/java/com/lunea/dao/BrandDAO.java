package com.lunea.dao;

import com.lunea.config.JpaConfig;
import com.lunea.entity.BrandEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockTimeoutException;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PessimisticLockException;
import jakarta.persistence.TypedQuery;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Map;
import org.hibernate.Session;
import org.hibernate.exception.ConstraintViolationException;

public final class BrandDAO {
    private BrandDAO() { }

    public static List<BrandEntity> findAll() {
        EntityManager em = JpaConfig.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<BrandEntity> query = em.createQuery(
                    "SELECT b FROM BrandEntity b ORDER BY b.name, b.id", BrandEntity.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public static BrandEntity findById(long id) {
        EntityManager em = JpaConfig.getEntityManagerFactory().createEntityManager();
        try {
            return em.find(BrandEntity.class, id);
        } finally {
            em.close();
        }
    }

    public static void insert(BrandEntity brand) {
        EntityManager em = JpaConfig.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            requireUniqueName(em, brand.getName(), null);
            em.persist(brand);
            transaction.commit();
        } catch (RuntimeException failure) {
            rollback(transaction, failure);
            if (isConstraintViolation(failure, "23505")) {
                throw duplicateNameError();
            }
            throw transactionFailure(failure);
        } finally {
            em.close();
        }
    }

    public static void update(BrandEntity brand) {
        EntityManager em = JpaConfig.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            requireById(em, brand.getId());
            requireUniqueName(em, brand.getName(), brand.getId());
            em.merge(brand);
            transaction.commit();
        } catch (RuntimeException failure) {
            rollback(transaction, failure);
            if (isConstraintViolation(failure, "23505")) {
                throw duplicateNameError();
            }
            throw transactionFailure(failure);
        } finally {
            em.close();
        }
    }

    public static void delete(BrandEntity brand) {
        EntityManager em = JpaConfig.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            requireById(em, brand.getId());
            if (hasProducts(em, brand.getId())) {
                throw brandHasProductsError();
            }
            em.remove(em.merge(brand));
            transaction.commit();
        } catch (RuntimeException failure) {
            rollback(transaction, failure);
            if (isConstraintViolation(failure, "23503")) {
                throw brandHasProductsError();
            }
            throw transactionFailure(failure);
        } finally {
            em.close();
        }
    }

    private static void requireById(EntityManager em, long id) {
        if (em.find(BrandEntity.class, id) == null) {
            throw new NotFoundException("Không tìm thấy thương hiệu");
        }
    }

    /** Cùng khóa cho các lượt ghi tên trùng nhau khi so sánh không phân biệt hoa thường. */
    private static void lockName(EntityManager em, String name) {
        String sql = "SELECT pg_advisory_xact_lock(hashtext('lunea.brand.name'), hashtext(lower(?)))";
        em.unwrap(Session.class).doWork(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, name);
                statement.execute();
            }
        });
    }

    private static void requireUniqueName(EntityManager em, String name, Long excludeId) {
        lockName(em, name);
        String jpql = "SELECT b.id FROM BrandEntity b WHERE LOWER(b.name) = LOWER(:name)"
                + (excludeId == null ? "" : " AND b.id <> :excludeId");
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        query.setParameter("name", name);
        if (excludeId != null) {
            query.setParameter("excludeId", excludeId);
        }
        if (!query.setMaxResults(1).getResultList().isEmpty()) {
            throw duplicateNameError();
        }
    }

    private static boolean hasProducts(EntityManager em, long brandId) {
        TypedQuery<Long> query = em.createQuery(
                "SELECT p.id FROM ProductEntity p WHERE p.brand.id = :brandId", Long.class);
        query.setParameter("brandId", brandId);
        query.setMaxResults(1);
        return !query.getResultList().isEmpty();
    }

    private static void rollback(EntityTransaction transaction, RuntimeException failure) {
        try {
            if (transaction.isActive()) {
                transaction.rollback();
            }
        } catch (RuntimeException rollbackFailure) {
            failure.addSuppressed(rollbackFailure);
        }
    }

    private static RuntimeException transactionFailure(RuntimeException failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof OptimisticLockException || cause instanceof PessimisticLockException
                    || cause instanceof LockTimeoutException) {
                return new BusinessException("Dữ liệu vừa thay đổi, vui lòng thử lại", failure);
            }
        }
        return failure;
    }

    private static boolean isConstraintViolation(Throwable error, String sqlState) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation && sqlState.equals(violation.getSQLState())) {
                return true;
            }
        }
        return false;
    }

    private static ValidationException duplicateNameError() {
        return new ValidationException(Map.of("name", "Tên thương hiệu đã tồn tại"));
    }

    private static BusinessException brandHasProductsError() {
        return new BusinessException("Không thể xóa thương hiệu đang có sản phẩm");
    }
}
