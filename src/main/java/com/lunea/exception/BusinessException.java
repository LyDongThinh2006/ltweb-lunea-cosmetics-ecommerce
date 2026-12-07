package com.lunea.exception;

public final class BusinessException extends AppException {
    public BusinessException(String message) { super(message); }
    public BusinessException(String message, Throwable cause) { super(message, cause); }
}
