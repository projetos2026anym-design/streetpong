package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum StatusConsumo {

    PENDENTE("P", "PENDENTE"),
    PAGO("G", "PAGO"),
    CANCELADO("C", "CANCELADO");

    public static final int MAX_LENGTH = 1;

    private static final Map<String, StatusConsumo> CODIGO_MAP =
            Arrays.stream(values()).collect(Collectors.toMap(StatusConsumo::getCodigo, Function.identity()));

    private final String codigo;
    private final String descricao;

    StatusConsumo(String codigo, String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public static StatusConsumo of(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        StatusConsumo status = CODIGO_MAP.get(codigo);
        if (status == null) {
            throw new EnumInvalidoException("StatusConsumo inválido: " + codigo);
        }
        return status;
    }

    public boolean isPago() {
        return this == PAGO;
    }
}
