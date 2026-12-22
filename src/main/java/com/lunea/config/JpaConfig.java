package com.lunea.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.Map;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public final class JpaConfig {
    private static final String DATA_SOURCE_NAME = "java:comp/env/jdbc/lunea";
    private static volatile EntityManagerFactory factory;

    private JpaConfig() { }

    public static synchronized void init() {
        if (factory != null && factory.isOpen()) return;
        DataSource dataSource;
        try {
            dataSource = InitialContext.doLookup(DATA_SOURCE_NAME);
        } catch (NamingException failure) {
            throw new IllegalStateException("Không tìm thấy DataSource " + DATA_SOURCE_NAME, failure);
        }
        factory = Persistence.createEntityManagerFactory("lunea", Map.of(
                "jakarta.persistence.nonJtaDataSource", dataSource));
    }

    public static EntityManager createEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        EntityManagerFactory current = factory;
        if (current == null || !current.isOpen()) {
            throw new IllegalStateException("JPA chưa được khởi tạo");
        }
        return current;
    }

    public static synchronized void close() {
        if (factory != null) {
            try {
                if (factory.isOpen()) factory.close();
            } finally {
                factory = null;
            }
        }
    }
}
