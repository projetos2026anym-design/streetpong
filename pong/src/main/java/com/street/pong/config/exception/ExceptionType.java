package com.street.pong.config.exception;

import lombok.Getter;

@Getter
public enum ExceptionType {
    ERROR("ERRO"),
    VALIDATION("VALIDAÇÃO");

    private final String titulo;

    ExceptionType(String titulo) {
        this.titulo = titulo;
    }
}
