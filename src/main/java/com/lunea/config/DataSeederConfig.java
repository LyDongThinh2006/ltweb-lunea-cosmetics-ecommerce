package com.lunea.config;

import com.lunea.entity.CouponEntity;
import com.lunea.entity.EmployeeEntity;
import com.lunea.entity.RegionEntity;
import com.lunea.entity.RoleEntity;
import com.lunea.entity.ShippingMethodEntity;
import com.lunea.entity.enums.EDiscountType;
import com.lunea.util.PasswordUtil;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DataSeederConfig {
    private static final Logger LOG = LoggerFactory.getLogger(DataSeederConfig.class);
        private static final String DEFAULT_ADMIN_EMAIL = "admin@lunea.vn";

    public void run() {
        TransactionUtil.execute(em -> {
            seedRoles(em);
            seedRegions(em);
            seedAdmin(em);
            seedShippingMethods(em);
            seedCoupons(em);
            return null;
        });
        if ("true".equalsIgnoreCase(System.getenv("LUNEA_SEED_DEMO"))) {
            new DemoDataSeeder().run();
        }
    }

    private void seedRoles(EntityManager em) {
        ensureRole(em, RoleEntity.ADMIN, "Quản trị hệ thống");
        ensureRole(em, RoleEntity.SALES, "Nhân viên bán hàng");
        ensureRole(em, RoleEntity.WAREHOUSE, "Nhân viên kho");
    }

    private void ensureRole(EntityManager em, String name, String description) {
        Long count = em.createQuery("SELECT COUNT(r) FROM RoleEntity r WHERE r.name = :name", Long.class)
            .setParameter("name", name)
            .getSingleResult();

        // chỉ chèn nếu vai trò đó chưa tồn tại
        if (count == 0) {
            em.persist(new RoleEntity(name, description));
        }
    }

    private void seedRegions(EntityManager em) {
        Long count = em.createQuery("SELECT COUNT(r) FROM RegionEntity r", Long.class).getSingleResult();
        if (count > 0) return;

        RegionEntity hcm = new RegionEntity("TP. Hồ Chí Minh", 1, null);
        RegionEntity hanoi = new RegionEntity("Hà Nội", 1, null);
        em.persist(hcm);
        em.persist(hanoi);

        List<RegionEntity> wards = List.of(
            new RegionEntity("Phường Bến Nghé", 2, hcm),
            new RegionEntity("Phường Bến Thành", 2, hcm),
            new RegionEntity("Phường Thảo Điền", 2, hcm),
            new RegionEntity("Phường Hoàn Kiếm", 2, hanoi),
            new RegionEntity("Phường Ba Đình", 2, hanoi),
            new RegionEntity("Phường Cầu Giấy", 2, hanoi)
        );

        for (RegionEntity ward : wards) {
            em.persist(ward);
        }
    }

    private void seedAdmin(EntityManager em) {
        // 1. Idempotent: kiểm tra trên UserEntity (bảng cha có UNIQUE email), có rồi thì bỏ qua khi restart
        Long existing = em.createQuery("SELECT COUNT(u) FROM UserEntity u WHERE u.email = :email", Long.class)
            .setParameter("email", DEFAULT_ADMIN_EMAIL)
            .getSingleResult();
        if (existing > 0) return;

        // 2. Lấy mật khẩu từ biến môi trường (không hardcode); thiếu thì cảnh báo và bỏ qua an toàn
        String adminPassword = System.getenv("ADMIN_PASSWORD");
        if (adminPassword == null || adminPassword.isBlank()) {
            LOG.warn("Chưa đặt biến môi trường ADMIN_PASSWORD; bỏ qua seed tài khoản ADMIN mặc định");
            return;
        }

        // 3. Lấy role ADMIN đã được seedRoles() tạo trước đó trong cùng transaction
        RoleEntity adminRole = em.createQuery("SELECT r FROM RoleEntity r WHERE r.name = :name", RoleEntity.class)
            .setParameter("name", RoleEntity.ADMIN)
            .getSingleResult();
        // 4. Băm mật khẩu bằng BCrypt (cost 12), lưu EmployeeEntity và chỉ log email (không log mật khẩu)
        EmployeeEntity admin = EmployeeEntity.create(
            "Quản trị viên LUNEA",
            DEFAULT_ADMIN_EMAIL,
            PasswordUtil.hash(adminPassword),
            "0900000001",
            LocalDate.now(),
            adminRole);
        em.persist(admin);
        LOG.info("Đã khởi tạo tài khoản ADMIN mặc định: {}", DEFAULT_ADMIN_EMAIL);
    }

    private void seedShippingMethods(EntityManager em) {
        Long count = em.createQuery("SELECT COUNT(s) FROM ShippingMethodEntity s", Long.class).getSingleResult();
        if (count > 0) return;

        em.persist(ShippingMethodEntity.create("Giao hàng tiêu chuẩn", new BigDecimal("30000"), 3, true));
        em.persist(ShippingMethodEntity.create("Giao hàng nhanh", new BigDecimal("50000"), 1, true));
    }

    private void seedCoupons(EntityManager em) {
        Long count = em.createQuery("SELECT COUNT(c) FROM CouponEntity c", Long.class).getSingleResult();
        if (count > 0) return;

        LocalDateTime now = LocalDateTime.now();
        em.persist(CouponEntity.create(
            "LUNEA10",
            EDiscountType.PERCENTAGE,
            new BigDecimal("10"),
            new BigDecimal("200000"),
            now.minusDays(1),
            now.plusMonths(6),
            100,
            true
        ));
        em.persist(CouponEntity.create(
            "GIAM30K",
            EDiscountType.FIXED_AMOUNT,
            new BigDecimal("30000"),
            new BigDecimal("300000"),
            now.minusDays(1),
            now.plusMonths(6),
            null,
            true
        ));
    }
}
