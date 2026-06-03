package com.re.bt3.exception;

/**
 * Exception cho lỗi quyền truy cập không đủ
 */
public class InsufficientPermissionException extends RuntimeException {
    public InsufficientPermissionException(String message) {
        super(message);
    }
}
