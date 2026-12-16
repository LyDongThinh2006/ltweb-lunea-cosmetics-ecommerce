package com.lunea.dao;

import com.lunea.config.ConnectionPool;
import com.lunea.dto.BrandDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class BrandDAO {
    public Optional<BrandDTO> findById(long id) {
        String sql = "SELECT id, name, origin, logo_url, description FROM brands WHERE id = ?";
        try (Connection connection = ConnectionPool.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                return Optional.of(new BrandDTO(rows.getLong("id"), rows.getString("name"),
                        rows.getString("origin"), rows.getString("logo_url"), rows.getString("description")));
            }
        } catch (SQLException failure) {
            throw new IllegalStateException("Không thể đọc thông tin thương hiệu", failure);
        }
    }
}
