package com.hospital.exception;

/**
 * 认证异常
 */
public class AuthException extends RuntimeException {
    
    private Integer code = 401;

    public AuthException(String message) {
        super(message);
    }

    public AuthException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
}
