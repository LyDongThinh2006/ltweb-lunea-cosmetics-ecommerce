package com.lunea.util;

import com.lunea.dto.CheckoutFormDTO;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.UUID;

public final class CheckoutDrafts {
    private static final String SESSION_KEY = "checkoutDrafts";
    private static final Duration TTL = Duration.ofMinutes(30);
    private static final int LIMIT = 10;

    private CheckoutDrafts() { }

    public static synchronized UUID save(HttpSession session, long customerId, CheckoutFormDTO form) {
        Instant now = Instant.now();
        var entries = new LinkedHashMap<UUID, Entry>();
        if (session.getAttribute(SESSION_KEY) instanceof Drafts drafts) {
            entries.putAll(drafts.entries);
            entries.values().removeIf(entry -> entry.customerId != customerId || !now.isBefore(entry.expiresAt));
        }
        if (entries.size() >= LIMIT) entries.pollFirstEntry();

        UUID id = UUID.randomUUID();
        entries.put(id, new Entry(customerId, now.plus(TTL), form));
        session.setAttribute(SESSION_KEY, new Drafts(entries));
        return id;
    }

    public static synchronized CheckoutFormDTO find(HttpSession session, long customerId, UUID id) {
        if (session != null && id != null && session.getAttribute(SESSION_KEY) instanceof Drafts drafts) {
            Entry entry = drafts.entries.get(id);
            if (entry != null && entry.customerId == customerId && Instant.now().isBefore(entry.expiresAt)) {
                return entry.form;
            }
        }
        return null;
    }

    public static UUID parseId(String value) {
        if (value == null || value.length() != 36) return null;
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException invalid) {
            return null;
        }
    }

    private static final class Drafts implements Serializable {
        private static final long serialVersionUID = 1L;
        private final LinkedHashMap<UUID, Entry> entries;

        private Drafts(LinkedHashMap<UUID, Entry> entries) {
            this.entries = entries;
        }
    }

    private static final class Entry implements Serializable {
        private static final long serialVersionUID = 1L;
        private final long customerId;
        private final Instant expiresAt;
        private final CheckoutFormDTO form;

        private Entry(long customerId, Instant expiresAt, CheckoutFormDTO form) {
            this.customerId = customerId;
            this.expiresAt = expiresAt;
            this.form = form;
        }
    }
}
