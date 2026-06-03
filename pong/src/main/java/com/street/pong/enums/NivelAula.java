package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum NivelAula {
    INICIANTE("I", "Iniciante"),
    INICIANTE_INTERMEDIARIO("N", "Iniciante/Intermediário"),
    INTERMEDIARIO("M", "Intermediário"),
    INTERMEDIARIO_AVANCADO("R", "Intermediário/Avançado"),
    AVANCADO("A", "Avançado");

    public static final int MAX_LENGTH = 1;

    private static final Map<String, NivelAula> CODIGO_MAP = Collections.unmodifiableMap(
            Arrays.stream(values())
                    .collect(Collectors.toMap(NivelAula::getCodigo, Function.identity()))
    );

    private final String codigo;
    private final String descricao;

    NivelAula(String codigo, String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public static NivelAula of(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        NivelAula nivelAula = CODIGO_MAP.get(codigo);

        if (nivelAula == null) {
            throw new EnumInvalidoException("NivelAula inválido: " + codigo);
        }

        return nivelAula;
    }
}
