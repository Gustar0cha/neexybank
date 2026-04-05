package com.neexy.bankapi.exception;

public class InvalidAccountOperationException extends BusinessException {

    public InvalidAccountOperationException(String message) {
        super(message);
    }
}
