package com.lunea.dao;

import com.lunea.dto.StatisticsQuery.DateRange;
import com.lunea.entity.OrderEntity;
import com.lunea.entity.PaymentEntity;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentStatus;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class StatisticsDAO {
    public List<OrderEntity> findOrders(EntityManager em, DateRange range) {
        return em.createQuery("""
                select distinct o from SalesOrder o
                left join fetch o.coupon
                join fetch o.items i
                join fetch i.variant v
                join fetch v.product p
                left join fetch p.category
                left join fetch p.brand
                where o.createdAt >= :start and o.createdAt < :end
                order by o.id
                """, OrderEntity.class)
                .setParameter("start", range.getStart().atStartOfDay())
                .setParameter("end", range.getEnd().plusDays(1).atStartOfDay())
                .getResultList();
    }

    public Map<Long, PaymentEntity> capturedPayments(EntityManager em, DateRange range) {
        return em.createQuery("""
                select p from PaymentEntity p join fetch p.order o
                where o.createdAt >= :start and o.createdAt < :end and p.status in :statuses
                """, PaymentEntity.class)
                .setParameter("start", range.getStart().atStartOfDay())
                .setParameter("end", range.getEnd().plusDays(1).atStartOfDay())
                .setParameter("statuses", Set.of(EPaymentStatus.COMPLETED, EPaymentStatus.REFUNDED))
                .getResultStream()
                .collect(Collectors.toMap(payment -> payment.getOrder().getId(), Function.identity()));
    }

    public Set<Long> priorPurchasers(EntityManager em, LocalDate before, Set<Long> buyers) {
        Set<Long> earlier = new HashSet<>();
        List<Long> ids = List.copyOf(buyers);
        for (int start = 0; start < ids.size(); start += 1000) {
            earlier.addAll(em.createQuery("""
                    select distinct o.customer.id from SalesOrder o
                    where o.customer.id in :buyers and o.status = :status and o.createdAt < :start
                    """, Long.class)
                    .setParameter("buyers", ids.subList(start, Math.min(start + 1000, ids.size())))
                    .setParameter("status", EOrderStatus.COMPLETED)
                    .setParameter("start", before.atStartOfDay())
                    .getResultList());
        }
        return earlier;
    }
}
