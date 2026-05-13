package com.pay.common.exception;

public class PayException extends RuntimeException {
    private final Integer code;

    public PayException(String message) {
        super(message);
        this.code = 500;
    }

    public PayException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
