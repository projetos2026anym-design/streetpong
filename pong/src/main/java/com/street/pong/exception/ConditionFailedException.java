package com.street.pong.exception;

public class ConditionFailedException extends RuntimeException {
    public ConditionFailedException(String message) {
        super(message);
    }
}
