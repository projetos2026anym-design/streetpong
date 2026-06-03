package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum SimNao {
    SIM("S"),
    NAO("N");

    public static final int MAX_LENGTH = 1;

    private static final Map<String, SimNao> CODIGO_MAP = Collections.unmodifiableMap(
            Arrays.stream(values())
                    .collect(Collectors.toMap(SimNao::getCodigo, Function.identity()))
    );

    private final String codigo;

    SimNao(String codigo) {
        this.codigo = codigo;
    }

    public static SimNao of(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        SimNao simNao = CODIGO_MAP.get(codigo);

        if (simNao == null) {
            throw new EnumInvalidoException("SimNao inválido: " + codigo);
        }

        return simNao;
    }

    public static SimNao of(boolean valor) {
        return valor ? SIM : NAO;
    }

    public boolean toBoolean() {
        return this == SIM;
    }

}
