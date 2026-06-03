package com.street.pong.exception.core;

import com.street.pong.config.exception.ExceptionType;

import java.io.Serial;

public abstract class AcessoNegadoException extends PongException {

    @Serial
    private static final long serialVersionUID = 1L;

    protected AcessoNegadoException(String msg, String contextToken) {
        super(msg, ExceptionType.ERROR, contextToken);
    }
}
