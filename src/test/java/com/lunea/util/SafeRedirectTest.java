package com.lunea.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SafeRedirectTest {
    @Test
    void allowsRelativePathsAndRejectsOpenRedirects() {
        assertEquals("/lunea/account/orders?page=2", SafeRedirect.resolve("/lunea", "/account/orders?page=2"));
        assertEquals("/lunea/home", SafeRedirect.resolve("/lunea", null));
        assertEquals("/lunea/home", SafeRedirect.resolve("/lunea", ""));
        assertEquals("/lunea/home", SafeRedirect.resolve("/lunea", "//evil.com"));
        assertEquals("/lunea/home", SafeRedirect.resolve("/lunea", "https://evil.com/phish"));
        assertEquals("/lunea/home", SafeRedirect.resolve("/lunea", "/\\evil.com"));
        assertEquals("/lunea/home", SafeRedirect.resolve("/lunea", "/home\r\nSet-Cookie: a=1"));
    }
}
