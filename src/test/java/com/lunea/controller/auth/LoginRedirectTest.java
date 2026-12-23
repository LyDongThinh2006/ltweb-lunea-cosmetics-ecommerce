package com.lunea.controller.auth;

import com.lunea.dto.SessionUserDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoginRedirectTest {
    private static final SessionUserDTO CUSTOMER = new SessionUserDTO(1L, "Khách", "CUSTOMER", null);
    private static final SessionUserDTO ADMIN = new SessionUserDTO(2L, "Admin", "EMPLOYEE", "ADMIN");
    private static final SessionUserDTO SALES = new SessionUserDTO(3L, "Sales", "EMPLOYEE", "SALES");
    private static final SessionUserDTO WAREHOUSE = new SessionUserDTO(4L, "Kho", "EMPLOYEE", "WAREHOUSE");

    @Test
    void routesEmployeesToAdminDashboardByDefaultAndCustomersToHome() {
        assertEquals("/home", LoginController.resolvePostLoginPath(CUSTOMER, ""));
        assertEquals("/home", LoginController.resolvePostLoginPath(CUSTOMER, null));
        assertEquals("/admin/dashboard", LoginController.resolvePostLoginPath(ADMIN, ""));
        assertEquals("/admin/dashboard", LoginController.resolvePostLoginPath(SALES, "/home"));
        assertEquals("/admin/dashboard", LoginController.resolvePostLoginPath(WAREHOUSE, "https://evil.com"));
    }

    @Test
    void preservesPermittedReturnUrlWithQueryString() {
        assertEquals("/account/orders/detail?id=7",
            LoginController.resolvePostLoginPath(CUSTOMER, "/account/orders/detail?id=7"));
        assertEquals("/product?slug=serum-b5",
            LoginController.resolvePostLoginPath(CUSTOMER, "/product?slug=serum-b5"));
        assertEquals("/admin/employees/edit?id=2",
            LoginController.resolvePostLoginPath(ADMIN, "/admin/employees/edit?id=2"));
        assertEquals("/admin/reviews",
            LoginController.resolvePostLoginPath(SALES, "/admin/reviews"));
        assertEquals("/admin/inventory",
            LoginController.resolvePostLoginPath(WAREHOUSE, "/admin/inventory"));
    }

    @Test
    void fallsBackToRoleHomeWhenReturnUrlIsForbiddenOrAuthRoute() {
        assertEquals("/home", LoginController.resolvePostLoginPath(CUSTOMER, "/admin/dashboard"));
        assertEquals("/admin/dashboard", LoginController.resolvePostLoginPath(ADMIN, "/account/profile"));
        assertEquals("/admin/dashboard", LoginController.resolvePostLoginPath(SALES, "/admin/employees"));
        assertEquals("/admin/dashboard", LoginController.resolvePostLoginPath(WAREHOUSE, "/admin/reviews"));
        assertEquals("/home", LoginController.resolvePostLoginPath(CUSTOMER, "/auth/login"));
    }
}
