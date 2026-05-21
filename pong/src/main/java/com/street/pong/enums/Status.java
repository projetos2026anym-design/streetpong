package com.street.pong.enums;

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
            throw new IllegalArgumentException("Status inválido: " + codigo);
        }

        return status;
    }

    public static Status of(Boolean value) {
        if (value == null) {
            return null;
        }

        return value ? ATIVO : INATIVO;
    }

    public static List<Status> valoresFiltro() {
        return List.of(ATIVO, INATIVO);
    }

    public static List<Status> valoresFiltroAtivo() {
        return List.of(ATIVO);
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



    @Override
    public String toString() {
        return codigo;
    }
}