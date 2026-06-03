package com.street.pong.dto.produto;

import com.street.pong.exception.DadosInvalidosException;

import java.math.BigDecimal;

public record AtualizarPrecoRequest(BigDecimal preco) {
    public AtualizarPrecoRequest {
        if (preco == null || preco.signum() < 0)
            throw new DadosInvalidosException("Preço inválido");
    }
}
