package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum Status {
    ATIVO("A", "ATIVO"),
    BLOQUEADO("B", "BLOQUEADO"),
    INATIVO("I", "INATIVO"),
    EXCLUIDO("E", "EXCLUÍDO");

    public static final int MAX_LENGTH = 1;

    private static final Map<String, Status> CODIGO_MAP = Collections.unmodifiableMap(
            Arrays.stream(values())
                    .collect(Collectors.toMap(Status::getCodigo, Function.identity()))
    );

    private final String codigo;
    private final String descricao;

    Status(String codigo, String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public static Status of(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        Status status = CODIGO_MAP.get(codigo);

        if (status == null) {
            throw new EnumInvalidoException("Status inválido: " + codigo);
        }

        return status;
    }

    public Status ativoInativo() {
        return isAtivo() ? INATIVO : ATIVO;
    }

    public boolean isAtivo() {
        return this == ATIVO;
    }

    public boolean isExcluido() {
        return this == EXCLUIDO;
    }

    public boolean isBloqueado() {return  this == BLOQUEADO;}

}