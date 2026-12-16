package com.lunea.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.Map;

public final class JpaConfig {
    private static volatile EntityManagerFactory factory;

    private JpaConfig() { }

    public static synchronized void init() {
        if (factory != null && factory.isOpen()) return;
        factory = Persistence.createEntityManagerFactory("lunea", Map.of(
                "jakarta.persistence.nonJtaDataSource", ConnectionPool.getDataSource()));
    }

    public static EntityManager createEntityManager() {
        EntityManagerFactory current = factory;
        if (current == null || !current.isOpen()) {
            throw new IllegalStateException("JPA chưa được khởi tạo");
        }
        return current.createEntityManager();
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
