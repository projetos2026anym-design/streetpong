package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;

import java.io.Serial;

public final class UsuarioSemPermissaoException extends PongException {

    @Serial
    private static final long serialVersionUID = 1L;

    public UsuarioSemPermissaoException(String msg, ExceptionType exceptionType) {
        super(msg, exceptionType, null);
    }
}
