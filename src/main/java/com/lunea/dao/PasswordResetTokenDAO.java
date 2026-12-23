package com.lunea.dao;

import com.lunea.entity.PasswordResetTokenEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.time.LocalDateTime;
import java.util.Optional;

public class PasswordResetTokenDAO {
    public Optional<PasswordResetTokenEntity> lockLatestActiveByUserId(EntityManager em, Long userId) {
        return em.createQuery(
                "SELECT t FROM PasswordResetTokenEntity t "
                    + "WHERE t.user.id = :userId AND t.invalidated = false AND t.usedAt IS NULL "
                    + "ORDER BY t.createdAt DESC, t.id DESC",
                PasswordResetTokenEntity.class)
            .setParameter("userId", userId)
            .setMaxResults(1)
            .setLockMode(LockModeType.PESSIMISTIC_WRITE)
            .getResultList()
            .stream()
            .findFirst();
    }

    public Optional<LocalDateTime> findLatestCreatedAtByUserId(EntityManager em, Long userId) {
        return em.createQuery(
                "SELECT t.createdAt FROM PasswordResetTokenEntity t "
                    + "WHERE t.user.id = :userId "
                    + "ORDER BY t.createdAt DESC, t.id DESC",
                LocalDateTime.class)
            .setParameter("userId", userId)
            .setMaxResults(1)
            .getResultList()
            .stream()
            .findFirst();
    }

    public int invalidateAllActiveByUserId(EntityManager em, Long userId) {
        return em.createQuery(
                "UPDATE PasswordResetTokenEntity t SET t.invalidated = true "
                    + "WHERE t.user.id = :userId AND t.invalidated = false AND t.usedAt IS NULL")
            .setParameter("userId", userId)
            .executeUpdate();
    }
}
