package com.lunea.filter;

import java.util.Set;

public final class Permissions {
    private static final Set<String> CUSTOMER_PATHS = Set.of(
            "/account/profile", "/account/password", "/account/checkout", "/account/orders",
            "/account/orders/detail", "/account/orders/cancel", "/account/payments/retry",
            "/account/payments/vnpay/retry", "/account/reviews");
    private static final Set<String> SALES_MODULES = Set.of(
            "/admin/products", "/admin/categories", "/admin/brands", "/admin/attributes", "/admin/skin-types",
            "/admin/reviews", "/admin/orders", "/admin/payments");
    private static final Set<String> WAREHOUSE_MODULES = Set.of(
            "/admin/inventory", "/admin/purchases", "/admin/suppliers");
    private static final Set<String> ADMIN_MODULES = Set.of(
            "/admin/coupons", "/admin/shipping", "/admin/employees", "/admin/customers");

    private Permissions() { }

    /** Kiểm tra route bảo vệ với loại tài khoản và vai trò do máy chủ xác thực. */
    public static boolean allows(boolean customer, String role, String path) {
        if (customer) {
            return CUSTOMER_PATHS.contains(path) || matches(path, "/account/addresses")
                    || matches(path, "/account/wishlist");
        }
        if ("ADMIN".equals(role)) {
            return "/admin/dashboard".equals(path) || "/admin/statistics".equals(path)
                    || matchesAny(path, SALES_MODULES)
                    || matchesAny(path, WAREHOUSE_MODULES) || matchesAny(path, ADMIN_MODULES);
        }
        if ("SALES".equals(role)) {
            return "/admin/dashboard".equals(path) || "/admin/statistics".equals(path)
                    || matchesAny(path, SALES_MODULES);
        }
        if ("WAREHOUSE".equals(role)) {
            return "/admin/dashboard".equals(path) || matchesAny(path, WAREHOUSE_MODULES);
        }
        return false;
    }

    private static boolean matchesAny(String path, Set<String> modules) {
        return modules.stream().anyMatch(module -> matches(path, module));
    }

    private static boolean matches(String path, String base) {
        return path.equals(base) || path.startsWith(base + "/");
    }
}
