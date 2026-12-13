package com.lunea.dao;

import com.lunea.entity.UserEntity;
import jakarta.persistence.EntityManager;

import java.util.Optional;

public class    UserDAO {
    public Optional<UserEntity> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(UserEntity.class, id));
    }

    public Optional<UserEntity> findByEmail(EntityManager em, String normalizedEmail) {
            return em.createQuery("SELECT u FROM UserEntity u WHERE u.email = :email", UserEntity.class)
                .setParameter("email", normalizedEmail)
                .getResultList()
                .stream()
                .findFirst();
    }

    public boolean existsByEmail(EntityManager em, String normalizeEmail) {
        Long count = em.createQuery("SELECT COUNT(u) FROM UserEntity u WHERE u.email = :email", Long.class)
            .setParameter("email", normalizeEmail)
            .getSingleResult();

        return count > 0;
    }
}
