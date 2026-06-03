package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum TipoUsuario {

    ADMIN("A"),
    ALUNO("L"),
    PROFESSOR("P"),
    FUNCIONARIO("F");

    public static final int MAX_LENGTH = 1;

    private static final Map<String, TipoUsuario> CODIGO_MAP =
            Arrays.stream(values()).collect(Collectors.toMap(TipoUsuario::getCodigo, Function.identity()));

    private final String codigo;

    TipoUsuario(String codigo) {
        this.codigo = codigo;
    }

    public static TipoUsuario of(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        TipoUsuario tipo = CODIGO_MAP.get(codigo);
        if (tipo == null) {
            throw new EnumInvalidoException("TipoUsuario inválido: " + codigo);
        }
        return tipo;
    }

    public boolean isProfessor() {
       return this == PROFESSOR;
    }
}
