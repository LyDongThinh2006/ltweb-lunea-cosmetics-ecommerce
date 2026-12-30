package com.lunea.dao;

import com.lunea.config.JpaConfig;
import com.lunea.dto.AdminPaymentDTO;
import com.lunea.entity.PaymentEntity;
import com.lunea.entity.enums.EPaymentStatus;
import com.lunea.exception.BusinessException;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import org.hibernate.Session;
import org.hibernate.exception.ConstraintViolationException;

public class PaymentDAO {
    private static final String ADMIN_PAYMENT_SELECT = """
            SELECT new com.lunea.dto.AdminPaymentDTO(p.id, o.id, o.orderCode, o.status, p.method, p.status,
                    p.amount, p.transactionCode, p.paidAt)
            FROM PaymentEntity p JOIN p.order o
            """;

    /** Caller khóa Order trước khi thay đổi các lần thanh toán. */
    public List<PaymentEntity> findByOrder(EntityManager em, long orderId) {
        TypedQuery<PaymentEntity> query = em.createQuery("""
                SELECT p FROM PaymentEntity p WHERE p.order.id = :orderId ORDER BY p.id
                """, PaymentEntity.class);
        query.setParameter("orderId", orderId);
        return query.getResultList();
    }

    public Map<Long, EPaymentStatus> findLatestStatuses(EntityManager em, List<Long> orderIds) {
        List<Object[]> rows = em.createQuery("""
                SELECT p.order.id, p.status FROM PaymentEntity p
                WHERE p.order.id IN :orderIds AND p.id = (
                    SELECT MAX(attempt.id) FROM PaymentEntity attempt WHERE attempt.order.id = p.order.id
                )
                """, Object[].class).setParameter("orderIds", orderIds).getResultList();
        Map<Long, EPaymentStatus> statuses = new HashMap<>();
        for (Object[] row : rows) {
            statuses.put((Long) row[0], (EPaymentStatus) row[1]);
        }
        return statuses;
    }

    public List<AdminPaymentDTO> findAdminPayments(int offset, int limit) {
        try (EntityManager em = JpaConfig.createEntityManager()) {
            return em.createQuery(ADMIN_PAYMENT_SELECT + "ORDER BY p.id DESC", AdminPaymentDTO.class)
                    .setFirstResult(offset).setMaxResults(limit).getResultList();
        }
    }

    public Optional<AdminPaymentDTO> findAdminPayment(long orderId, long paymentId) {
        try (EntityManager em = JpaConfig.createEntityManager()) {
            return em.createQuery(ADMIN_PAYMENT_SELECT + "WHERE o.id = :orderId AND p.id = :paymentId",
                            AdminPaymentDTO.class)
                    .setParameter("orderId", orderId).setParameter("paymentId", paymentId)
                    .getResultList().stream().findFirst();
        }
    }

    /** Tìm mã đơn hàng theo mã lần thanh toán để khóa Order trước khi cập nhật callback VNPAY. */
    public OptionalLong findOrderIdByPaymentId(EntityManager em, long paymentId) {
        try {
            Long orderId = em.createQuery(
                    "SELECT p.order.id FROM PaymentEntity p WHERE p.id = :paymentId", Long.class)
                    .setParameter("paymentId", paymentId)
                    .getSingleResult();
            return orderId == null ? OptionalLong.empty() : OptionalLong.of(orderId);
        } catch (NoResultException failure) {
            return OptionalLong.empty();
        }
    }

    /** Cập nhật ràng buộc CHECK của payments.method trên PostgreSQL cũ để cho phép giá trị VNPAY. */
    public void ensurePaymentMethodConstraint() {
        TransactionUtil.execute(em -> {
            em.unwrap(Session.class).doWork(connection -> {
                String sql = """
                        SELECT c.conname, pg_get_constraintdef(c.oid)
                        FROM pg_constraint c
                        JOIN pg_class t ON t.oid = c.conrelid
                        JOIN pg_namespace n ON n.oid = t.relnamespace
                        WHERE t.relname = 'payments'
                          AND n.nspname = current_schema()
                          AND c.contype = 'c'
                        """;
                List<String> outdatedConstraints = new ArrayList<>();
                try (PreparedStatement ps = connection.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String name = rs.getString(1);
                        String definition = rs.getString(2);
                        if (definition != null && definition.contains("method")
                                && definition.contains("BANK_TRANSFER")
                                && !definition.contains("VNPAY")) {
                            outdatedConstraints.add(name);
                        }
                    }
                }
                if (outdatedConstraints.isEmpty()) {
                    return;
                }
                try (Statement stmt = connection.createStatement()) {
                    for (String name : outdatedConstraints) {
                        String quoted = "\"" + name.replace("\"", "\"\"") + "\"";
                        stmt.execute("ALTER TABLE payments DROP CONSTRAINT " + quoted);
                    }
                    stmt.execute("""
                            ALTER TABLE payments
                            ADD CONSTRAINT payments_method_check
                            CHECK (method IN ('COD', 'BANK_TRANSFER', 'VNPAY'))
                            """);
                }
            });
            return null;
        });
    }

    /** Kiểm tra ràng buộc unique ngay sau khi ghi mã giao dịch, trước khi đổi trạng thái đơn. */
    public void flushTransferConfirmation(EntityManager em) {
        try {
            em.flush();
        } catch (PersistenceException failure) {
            for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                if (cause instanceof ConstraintViolationException violation && "23505".equals(violation.getSQLState())) {
                    throw new BusinessException("Mã giao dịch đã được sử dụng", failure);
                }
            }
            throw failure;
        }
    }
}
