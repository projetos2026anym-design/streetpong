package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum StatusMensalidade {

    PENDENTE("P", "PENDENTE"),
    PAGO("G", "PAGO"),
    ATRASADO("T", "ATRASADO"),
    CANCELADO("C", "CANCELADO");

    public static final int MAX_LENGTH = 1;

    private static final Map<String, StatusMensalidade> CODIGO_MAP =
            Arrays.stream(values()).collect(Collectors.toMap(StatusMensalidade::getCodigo, Function.identity()));

    private final String codigo;
    private final String descricao;

    StatusMensalidade(String codigo, String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public static StatusMensalidade of(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        StatusMensalidade status = CODIGO_MAP.get(codigo);
        if (status == null) {
            throw new EnumInvalidoException("StatusMensalidade inválido: " + codigo);
        }
        return status;
    }

    public boolean isPago() {
        return this == PAGO;
    }

    public boolean isPendente() {
        return this == PENDENTE;
    }
}
