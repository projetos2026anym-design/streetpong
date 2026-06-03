package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;
import com.street.pong.exception.core.PongException;

import java.io.Serial;

public class ErroArmazenamentoException extends PongException {

    @Serial
    private static final long serialVersionUID = 1L;

    public ErroArmazenamentoException(String message, Throwable cause) {
        super(message, ExceptionType.ERROR);
        initCause(cause);
    }
}
