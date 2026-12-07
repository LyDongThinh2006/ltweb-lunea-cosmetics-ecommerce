package com.lunea.exception;

public final class NotFoundException extends AppException {
    public NotFoundException() { super("Không tìm thấy dữ liệu"); }
    public NotFoundException(String message) { super(message); }
}
