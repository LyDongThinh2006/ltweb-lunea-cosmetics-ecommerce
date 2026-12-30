package com.lunea.filter;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PermissionsTest {
    @Test
    void enforcesTheDocumentedRouteMatrix() {
        check(Set.of("CUSTOMER"), "/account/profile", "/account/password", "/account/addresses/edit",
                "/account/wishlist", "/account/checkout", "/account/orders", "/account/orders/detail",
                "/account/orders/cancel", "/account/payments/retry", "/account/payments/vnpay/retry",
                "/account/reviews");
        check(Set.of("ADMIN", "SALES"), "/admin/products", "/admin/categories", "/admin/brands/edit",
                "/admin/attributes", "/admin/skin-types", "/admin/reviews", "/admin/orders/detail", "/admin/payments");
        check(Set.of("ADMIN", "WAREHOUSE"), "/admin/inventory", "/admin/purchases", "/admin/suppliers");
        check(Set.of("ADMIN"), "/admin/coupons", "/admin/shipping", "/admin/employees", "/admin/customers");
        check(Set.of("ADMIN", "SALES", "WAREHOUSE"), "/admin/dashboard");
        check(Set.of(), "/admin/orders-other", "/admin/roles", "/admin/dashboard/other", "/admin",
                "/account", "/account/addresses-other", "/account/orders/other", "/cart", "/home");
        assertFalse(Permissions.allows(false, null, "/admin/dashboard"));
        assertFalse(Permissions.allows(true, "ADMIN", "/admin/orders"));
    }

    private static void check(Set<String> allowed, String... paths) {
        for (String path : paths) {
            for (String role : List.of("CUSTOMER", "ADMIN", "SALES", "WAREHOUSE", "OTHER")) {
                boolean customer = "CUSTOMER".equals(role);
                assertEquals(allowed.contains(role), Permissions.allows(customer, customer ? null : role, path),
                        role + " " + path);
            }
        }
    }
}
