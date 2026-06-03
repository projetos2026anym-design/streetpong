package com.street.pong.exception;

import com.street.pong.exception.core.AcessoNegadoException;

import java.io.Serial;

public class SemRoleAliancaException extends AcessoNegadoException {

    @Serial
    private static final long serialVersionUID = 1L;

    public SemRoleAliancaException(String msg, String contextToken) {
        super(msg, contextToken);
    }
}
