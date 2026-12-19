package com.lunea.dao;

import com.lunea.entity.PaymentEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class PaymentDAO {
    /** Caller khóa Order trước khi thay đổi các lần thanh toán. */
    public List<PaymentEntity> findByOrder(EntityManager em, long orderId) {
        TypedQuery<PaymentEntity> query = em.createQuery("""
                SELECT p FROM PaymentEntity p WHERE p.order.id = :orderId ORDER BY p.id
                """, PaymentEntity.class);
        query.setParameter("orderId", orderId);
        return query.getResultList();
    }
}
