package com.street.pong.dto.produto;

import com.street.pong.enums.CategoriaProduto;
import com.street.pong.model.Produto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProdutoResponse(
        UUID uuid,
        String nome,
        BigDecimal preco,
        int estoque,
        CategoriaProduto categoria,
        String descricao
) {

    public static ProdutoResponse of(Produto produto) {
        return new ProdutoResponse(
                produto.getUuid(),
                produto.getNome(),
                produto.getPreco(),
                produto.getEstoque(),
                produto.getCategoria(),
                produto.getDescricao()
        );
    }
}
