package com.street.pong.dto.produto;

import com.street.pong.enums.CategoriaProduto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProdutoCadastroRequest(
        @NotBlank
        String nome,

        @NotNull
        @DecimalMin("0.00")
        BigDecimal preco,

        @Min(0)
        int estoque,

        @NotNull
        CategoriaProduto categoria,

        String descricao
) {
}
