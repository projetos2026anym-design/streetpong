package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum CategoriaProduto {

    BEBIDA("B", "BEBIDA"),
    MATERIAL("M", "MATERIAL"),
    OUTRO("O", "OUTRO");

    public static final int MAX_LENGTH = 1;

    private static final Map<String, CategoriaProduto> CODIGO_MAP =
            Arrays.stream(values()).collect(Collectors.toMap(CategoriaProduto::getCodigo, Function.identity()));

    private final String codigo;
    private final String descricao;

    CategoriaProduto(String codigo, String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public static CategoriaProduto of(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        CategoriaProduto categoria = CODIGO_MAP.get(codigo);
        if (categoria == null) {
            throw new EnumInvalidoException("CategoriaProduto inválida: " + codigo);
        }
        return categoria;
    }
}
