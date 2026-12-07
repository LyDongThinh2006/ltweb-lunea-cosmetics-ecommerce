package com.lunea.exception;

public final class ForbiddenException extends AppException {
    public ForbiddenException() { super("Bạn không có quyền truy cập"); }
    public ForbiddenException(String message) { super(message); }
}
