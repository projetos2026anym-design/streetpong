package com.street.pong.exception;

import com.street.pong.exception.core.AcessoNegadoException;

import java.io.Serial;

public class SemRoleException extends AcessoNegadoException {

    @Serial
    private static final long serialVersionUID = 1L;

    public SemRoleException(String msg, String contextToken) {
        super(msg, contextToken);
    }
}
