package com.lunea.util;

import org.hibernate.exception.ConstraintViolationException;

public final class PersistenceUtil {
    private static final String PG_UNIQUE_VIOLATION_SQLSTATE = "23505";

    private PersistenceUtil() { }

    /**
     * Duyệt chuỗi nguyên nhân lỗi (getCause) để phát hiện vi phạm ràng buộc UNIQUE dưới PostgreSQL.
     * Nếu SQLState bị null (trường hợp giả lập trong unit test), vẫn nhận diện theo ConstraintViolationException.
     */
    public static boolean isUniqueConstraintViolation(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation) {
                String sqlState = violation.getSQLState();
                return sqlState == null || PG_UNIQUE_VIOLATION_SQLSTATE.equals(sqlState);
            }
        }
        return false;
    }
}
