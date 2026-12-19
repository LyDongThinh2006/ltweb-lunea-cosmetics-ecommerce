package com.lunea.util;

import com.lunea.config.JpaConfig;
import com.lunea.exception.BusinessException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockTimeoutException;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PessimisticLockException;
import java.sql.PreparedStatement;
import java.util.function.Function;
import org.hibernate.Session;

public final class TransactionUtil {
    private TransactionUtil() { }

    public static <T> T readSnapshot(Function<EntityManager, T> work) {
        return execute(em -> {
            em.unwrap(Session.class).doWork(connection -> {
                try (PreparedStatement statement = connection.prepareStatement(
                        "SET TRANSACTION ISOLATION LEVEL REPEATABLE READ READ ONLY")) {
                    statement.execute();
                }
            });
            return work.apply(em);
        });
    }

    public static <T> T execute(Function<EntityManager, T> work) {
        try (EntityManager em = JpaConfig.createEntityManager()) {
            EntityTransaction transaction = em.getTransaction();
            try {
                transaction.begin();
                T result = work.apply(em);
                transaction.commit();
                return result;
            } catch (RuntimeException failure) {
                try {
                    if (transaction.isActive()) transaction.rollback();
                } catch (RuntimeException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                    if (cause instanceof OptimisticLockException || cause instanceof PessimisticLockException
                            || cause instanceof LockTimeoutException) {
                        throw new BusinessException("Dữ liệu vừa thay đổi, vui lòng thử lại", failure);
                    }
                }
                throw failure;
            }
        }
    }
}
