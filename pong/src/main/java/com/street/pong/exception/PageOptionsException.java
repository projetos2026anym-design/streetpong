package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;
import com.street.pong.exception.core.PongException;

import java.io.Serial;

public class PageOptionsException extends PongException {

    @Serial
    private static final long serialVersionUID = -8153557218276831551L;

    public PageOptionsException(String message, ExceptionType exceptionType) {
        super(message, exceptionType);
    }
}
