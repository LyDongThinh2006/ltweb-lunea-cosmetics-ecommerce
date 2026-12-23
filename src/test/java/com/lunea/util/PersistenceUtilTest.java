package com.lunea.util;

import java.sql.SQLException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersistenceUtilTest {

    @Test
    void detectsWrappedPostgresUniqueViolation23505() {
        ConstraintViolationException unique = new ConstraintViolationException(
            "duplicate key", new SQLException("duplicate", "23505"), "uk_users_email");
        RuntimeException wrapped = new RuntimeException("commit failed", unique);

        assertTrue(PersistenceUtil.isUniqueConstraintViolation(wrapped));
    }

    @Test
    void rejectsNonUniqueConstraintViolationsSuchAsForeignKey23503() {
        ConstraintViolationException fk = new ConstraintViolationException(
            "fk violation", new SQLException("foreign key", "23503"), "fk_address_ward");

        assertFalse(PersistenceUtil.isUniqueConstraintViolation(fk));
        assertFalse(PersistenceUtil.isUniqueConstraintViolation(new IllegalStateException("other")));
        assertFalse(PersistenceUtil.isUniqueConstraintViolation(null));
    }

    @Test
    void acceptsConstraintViolationWithoutSqlStateForUnitTestCompatibility() {
        ConstraintViolationException noState = new ConstraintViolationException(
            "duplicate", new SQLException("duplicate"), "uk_test");

        assertTrue(PersistenceUtil.isUniqueConstraintViolation(noState));
    }
}
