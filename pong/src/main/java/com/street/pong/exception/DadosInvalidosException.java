package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;
import com.street.pong.exception.core.PongException;

import java.io.Serial;

public class DadosInvalidosException extends PongException {
    @Serial
    private static final long serialVersionUID = 1L;

    public DadosInvalidosException(String message, ExceptionType exceptionType, String contextToken) {
        super(message, exceptionType, contextToken);
    }

    public DadosInvalidosException(String message, ExceptionType exceptionType) {
        this(message, exceptionType, null);
    }

    public DadosInvalidosException(String message) {
        this(message, ExceptionType.ERROR, null);
    }
}
