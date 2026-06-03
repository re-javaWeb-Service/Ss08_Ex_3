package com.re.bt3.exception;

/**
 * Exception cho lỗi xác thực OTP
 */
public class InvalidOtpException extends RuntimeException {
    public InvalidOtpException(String message) {
        super(message);
    }
}
