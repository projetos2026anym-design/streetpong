package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;
import com.street.pong.exception.core.PongException;

import java.io.Serial;

public class RegistroNaoEncontradoException extends PongException {

    @Serial
    private static final long serialVersionUID = 1L;

    public RegistroNaoEncontradoException(String message) {
        super(message, ExceptionType.ERROR);
    }
}
