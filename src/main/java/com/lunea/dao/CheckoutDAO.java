package com.lunea.dao;

import com.lunea.config.JpaConfig;
import com.lunea.dto.CheckoutDTO.AddressOption;
import com.lunea.dto.CheckoutDTO.ShippingOption;
import com.lunea.entity.AddressEntity;
import com.lunea.entity.CouponEntity;
import com.lunea.entity.RegionEntity;
import com.lunea.entity.ShippingMethodEntity;
import com.lunea.exception.NotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CheckoutDAO {
    private final ShippingMethodDAO shippingMethodDAO = new ShippingMethodDAO();

    public List<AddressOption> findAddresses(long customerId) {
        try (EntityManager em = JpaConfig.createEntityManager()) {
            TypedQuery<AddressEntity> query = em.createQuery("""
                    SELECT a FROM AddressEntity a
                    JOIN FETCH a.ward ward LEFT JOIN FETCH ward.parent
                    WHERE a.customer.id = :customerId AND a.archived = false
                    ORDER BY a.isDefault DESC, a.id
                    """, AddressEntity.class);
            query.setParameter("customerId", customerId);

            List<AddressOption> addresses = new ArrayList<>();
            for (AddressEntity address : query.getResultList()) {
                RegionEntity ward = address.getWard();
                RegionEntity province = ward.getParent();
                addresses.add(new AddressOption(address.getId(), address.getReceiverName(), address.getReceiverPhone(),
                        address.getStreet(), ward.getName(), province == null ? null : province.getName()));
            }
            return addresses;
        }
    }

    public List<ShippingOption> findActiveShippingMethods() {
        try (EntityManager em = JpaConfig.createEntityManager()) {
            List<ShippingOption> methods = new ArrayList<>();
            for (ShippingMethodEntity method : shippingMethodDAO.findAllActive(em)) {
                methods.add(new ShippingOption(method.getId(), method.getName(), method.getBaseFee(),
                        method.getEstimatedDays()));
            }
            return methods;
        }
    }

    public Optional<BigDecimal> findCouponDiscount(String code, BigDecimal subtotal, LocalDateTime at) {
        if (code == null || subtotal == null || at == null) {
            return Optional.empty();
        }
        try (EntityManager em = JpaConfig.createEntityManager()) {
            TypedQuery<CouponEntity> query = em.createQuery("""
                    SELECT c FROM CouponEntity c
                    WHERE c.code = :code AND c.isActive = true AND c.minOrderValue <= :subtotal
                      AND (c.usageLimit IS NULL OR c.usedCount < c.usageLimit)
                    """, CouponEntity.class);
            query.setParameter("code", code);
            query.setParameter("subtotal", subtotal);

            CouponEntity coupon = query.getSingleResult();
            if (at.isBefore(coupon.getStartDate()) || at.isAfter(coupon.getEndDate())) {
                return Optional.empty();
            }
            return Optional.of(coupon.discountFor(subtotal, at));
        } catch (NoResultException failure) {
            return Optional.empty();
        }
    }

    /** Caller đã khóa Customer của địa chỉ trong cùng transaction. */
    public AddressEntity lockOwnedAddress(EntityManager em, long customerId, long addressId) {
        TypedQuery<AddressEntity> query = em.createQuery("""
                SELECT a FROM AddressEntity a
                WHERE a.id = :addressId AND a.customer.id = :customerId AND a.archived = false
                """, AddressEntity.class);
        query.setParameter("addressId", addressId);
        query.setParameter("customerId", customerId);
        query.setLockMode(LockModeType.PESSIMISTIC_WRITE);
        try {
            return query.getSingleResult();
        } catch (NoResultException failure) {
            throw new NotFoundException("Địa chỉ giao hàng không hợp lệ");
        }
    }
}
