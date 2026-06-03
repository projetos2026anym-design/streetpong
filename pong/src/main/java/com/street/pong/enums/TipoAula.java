package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum TipoAula {
    TURMA("T", "Turma"),
    PERSONAL("P", "Personal"),
    PERSONAL_DUPLO("D", "Personal Duplo");

    public static final int MAX_LENGTH = 1;

    private static final Map<String, TipoAula> CODIGO_MAP = Collections.unmodifiableMap(
            Arrays.stream(values())
                    .collect(Collectors.toMap(TipoAula::getCodigo, Function.identity()))
    );

    private final String codigo;
    private final String descricao;

    TipoAula(String codigo, String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public static TipoAula of(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        TipoAula tipoAula = CODIGO_MAP.get(codigo);

        if (tipoAula == null) {
            throw new EnumInvalidoException("TipoAula inválido: " + codigo);
        }

        return tipoAula;
    }
}
