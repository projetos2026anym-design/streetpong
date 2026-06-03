package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;
import com.street.pong.exception.core.PongException;

import java.io.Serial;

public class EntidadeNaoEncontradaException extends PongException {

    @Serial
    private static final long serialVersionUID = 8642248455796140223L;

    public EntidadeNaoEncontradaException(String entidade, boolean masculino) {
        super(String.format("%s não %s.", entidade, masculino ? "encontrado" : "encontrada"), ExceptionType.ERROR);
    }
}
