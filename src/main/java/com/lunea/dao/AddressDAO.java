package com.lunea.dao;

import com.lunea.entity.AddressEntity;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class AddressDAO {

    public Optional<AddressEntity> findOwned(EntityManager em, Long addressId, Long customerId) {
        return em.createQuery(
            "SELECT a FROM AddressEntity a JOIN FETCH a.ward w LEFT JOIN FETCH w.parent "
            + "WHERE a.id = :id AND a.customer.id = :customerId AND a.archived = false",
            AddressEntity.class
        )
            .setParameter("id", addressId)
            .setParameter("customerId", customerId)
            .getResultList()
            .stream().findFirst();
    }

    public List<AddressEntity> findActiveByCustomer(EntityManager em, Long customerId) {
        return em.createQuery(
            "SELECT a FROM AddressEntity a JOIN FETCH a.ward w LEFT JOIN FETCH w.parent " +
                "WHERE a.customer.id = :customerId AND a.archived = false "
                + "ORDER BY a.isDefault DESC, a.id DESC",
            AddressEntity.class
        )
            .setParameter("customerId", customerId)
            .getResultList();
    }

    public long countActiveByCustomer(EntityManager em, Long customerId) {
        return em.createQuery(
            "SELECT COUNT(a) FROM AddressEntity a WHERE a.customer.id = :customerId AND a.archived = false",
            Long.class
        )
            .setParameter("customerId", customerId)
            .getSingleResult();
    }

    public void clearDefaultForCustomer(EntityManager em, Long customerId) {
        List<AddressEntity> currentDefaults = em.createQuery(
                "SELECT a FROM AddressEntity a "
                    + "WHERE a.customer.id = :customerId AND a.isDefault = true",
                AddressEntity.class)
            .setParameter("customerId", customerId)
            .getResultList();

        for (AddressEntity address : currentDefaults) {
            address.markDefault(false);
        }
    }

    public Optional<AddressEntity> findLatestActiveExcluding(
        EntityManager em, Long customerId, Long excludeAddressId) {
        return em.createQuery(
                "SELECT a FROM AddressEntity a "
                    + "WHERE a.customer.id = :customerId AND a.archived = false AND a.id <> :excludeId "
                    + "ORDER BY a.id DESC",
                AddressEntity.class)
            .setParameter("customerId", customerId)
            .setParameter("excludeId", excludeAddressId)
            .setMaxResults(1)
            .getResultList()
            .stream()
            .findFirst();
    }
}
