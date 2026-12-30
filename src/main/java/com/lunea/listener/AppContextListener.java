package com.lunea.listener;

import com.lunea.config.DataSeederConfig;
import com.lunea.config.JpaConfig;
import com.lunea.dao.PaymentDAO;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
            new PaymentDAO().ensurePaymentMethodConstraint();
            new DataSeederConfig().run();
            LOG.info("LUNEA khởi động thành công");
        } catch (RuntimeException failure) {
            try {
                closeResources();
            } catch (RuntimeException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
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
            ValidationUtil.close();
        }
    }
}
