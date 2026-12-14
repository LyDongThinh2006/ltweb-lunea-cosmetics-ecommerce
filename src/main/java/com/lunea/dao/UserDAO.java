package com.lunea.dao;

import com.lunea.entity.CustomerEntity;
import com.lunea.entity.SkinTypeEntity;
import com.lunea.entity.UserEntity;
import jakarta.persistence.EntityManager;

import java.util.List;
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

    public Optional<CustomerEntity> findCustomerWithSkinType(EntityManager em, Long customerId) {
        return em.createQuery(
                "SELECT c FROM CustomerEntity c LEFT JOIN FETCH c.skinType WHERE c.id = :id",
                CustomerEntity.class)
            .setParameter("id", customerId)
            .getResultList()
            .stream()
            .findFirst();
    }

    public List<SkinTypeEntity> findAllSkinTypes(EntityManager em) {
        return em.createQuery("SELECT s FROM SkinTypeEntity s ORDER BY s.name ASC", SkinTypeEntity.class)
            .getResultList();
    }
}
