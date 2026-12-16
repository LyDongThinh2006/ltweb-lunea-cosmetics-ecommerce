package com.lunea.dao;

import com.lunea.config.ConnectionPool;
import com.lunea.entity.CartEntity;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.enums.EProductStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import org.hibernate.Session;

public class CartDAO {
    public boolean isVariantSellable(long variantId) {
        try (Connection connection = ConnectionPool.getConnection()) {
            return isVariantSellable(connection, variantId);
        } catch (SQLException failure) {
            throw new IllegalStateException("Không thể kiểm tra biến thể sản phẩm", failure);
        }
    }

    public boolean isVariantSellable(EntityManager em, long variantId) {
        return em.unwrap(Session.class).doReturningWork(connection -> isVariantSellable(connection, variantId));
    }

    public CustomerEntity lockCustomer(EntityManager em, long customerId) {
        return em.find(CustomerEntity.class, customerId, LockModeType.PESSIMISTIC_WRITE);
    }

    public Optional<CartEntity> lockByCustomer(EntityManager em, long customerId) {
        return em.createQuery("SELECT c FROM CartEntity c WHERE c.customer.id = :customerId", CartEntity.class)
                .setParameter("customerId", customerId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList().stream().findFirst();
    }

    private boolean isVariantSellable(Connection connection, long variantId) throws SQLException {
        String sql = """
                SELECT 1
                FROM product_variants v
                JOIN products p ON p.id = v.product_id
                WHERE v.id = ? AND v.is_active AND p.status = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, variantId);
            statement.setString(2, EProductStatus.ACTIVE.name());
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }
}
