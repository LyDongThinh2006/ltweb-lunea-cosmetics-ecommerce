package com.lunea.listener;

import com.lunea.config.JpaConfig;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.lunea.config.DataSeederConfig;

@WebListener
public final class AppContextListener implements ServletContextListener {
    private static final Logger LOG = LoggerFactory.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            String secure = System.getenv("SESSION_COOKIE_SECURE");
            if (secure != null && !secure.equalsIgnoreCase("true") && !secure.equalsIgnoreCase("false")) {
                throw new IllegalStateException("SESSION_COOKIE_SECURE phải là true hoặc false");
            }
            event.getServletContext().getSessionCookieConfig().setSecure(Boolean.parseBoolean(secure));
            ValidationUtil.init();
            JpaConfig.init();
            new DataSeederConfig().run();
            LOG.info("LUNEA khởi động thành công");
        } catch (RuntimeException failure) {
            closeResources();
            LOG.error("Không thể khởi động LUNEA; kiểm tra cấu hình và kết nối database", failure);
            throw failure;
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        closeResources();
    }

    private static void closeResources() {
        try {
            JpaConfig.close();
        } finally {
            try {
                ValidationUtil.close();
            } finally {
                deregisterJdbcDrivers();
            }
        }
    }

    private static void deregisterJdbcDrivers() {
        // Driver được đóng gói trong WAR cần được gỡ khi redeploy Tomcat.
        ClassLoader loader = AppContextListener.class.getClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() == loader) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException failure) {
                    LOG.warn("Không thể gỡ JDBC driver khi dừng ứng dụng", failure);
                }
            }
        }
    }
}
