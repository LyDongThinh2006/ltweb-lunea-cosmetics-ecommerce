package com.lunea.config;

import java.sql.Connection;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public final class ConnectionPool {
    private static final String RESOURCE_NAME = "java:comp/env/jdbc/lunea";

    private ConnectionPool() { }

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    static DataSource getDataSource() {
        try {
            return InitialContext.doLookup(RESOURCE_NAME);
        } catch (NamingException failure) {
            throw new IllegalStateException("Không tìm thấy DataSource " + RESOURCE_NAME, failure);
        }
    }
}
