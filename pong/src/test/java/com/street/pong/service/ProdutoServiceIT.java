package com.street.pong.service;

import com.street.pong.AbstractIntegrationIT;
import com.street.pong.dto.produto.AtualizarPrecoRequest;
import com.street.pong.dto.produto.ProdutoCadastroRequest;
import com.street.pong.enums.CategoriaProduto;
import com.street.pong.exception.DadosInvalidosException;
import com.street.pong.exception.PreCondicaoFalhouException;
import com.street.pong.enums.Status;
import com.street.pong.model.Produto;
import org.assertj.core.api.SoftAssertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class ProdutoServiceIT extends AbstractIntegrationIT {

    @Autowired
    private ProdutoService produtoService;

    private ProdutoCadastroRequest novoCadastro() {
        return new ProdutoCadastroRequest("Raquete Pro", new BigDecimal("150.00"), 10,
                CategoriaProduto.BEBIDA, "Raquete profissional");
    }

    @Test
    public void cadastrar() {
        Produto produto = produtoService.cadastrar(novoCadastro());

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(produto.getUuid()).isNotNull();
            s.assertThat(produto.getNome()).isEqualTo("Raquete Pro");
            s.assertThat(produto.getPreco()).isEqualByComparingTo("150.00");
            s.assertThat(produto.getEstoque()).isEqualTo(10);
            s.assertThat(produto.getCategoria()).isEqualTo(CategoriaProduto.BEBIDA);
            s.assertThat(produto.getDescricao()).isEqualTo("Raquete profissional");
            s.assertThat(produto.getStatus()).isEqualTo(Status.ATIVO);
        });
    }

    @Test
    public void atualizarPreco() {
        Produto produto = produtoService.cadastrar(novoCadastro());
        Produto atualizado = produtoService.atualizarPreco(produto.getUuid(), new AtualizarPrecoRequest(new BigDecimal("200.00")));

        assertThat(atualizado.getPreco()).isEqualByComparingTo("200.00");
    }

    @Test(expectedExceptions = DadosInvalidosException.class,
            expectedExceptionsMessageRegExp = "Preço inválido")
    public void atualizarPrecoNegativo() {
        Produto produto = produtoService.cadastrar(novoCadastro());
        produtoService.atualizarPreco(produto.getUuid(), new AtualizarPrecoRequest(new BigDecimal("-1.00")));
    }

    @Test
    public void adicionarEstoque() {
        Produto produto = produtoService.cadastrar(novoCadastro());
        Produto atualizado = produtoService.adicionarEstoque(produto.getUuid(), 5);

        assertThat(atualizado.getEstoque()).isEqualTo(15);
    }

    @Test
    public void removerEstoque() {
        Produto produto = produtoService.cadastrar(novoCadastro());
        Produto atualizado = produtoService.removerEstoque(produto.getUuid(), 3);

        assertThat(atualizado.getEstoque()).isEqualTo(7);
    }

    @Test(expectedExceptions = PreCondicaoFalhouException.class,
            expectedExceptionsMessageRegExp = "Estoque insuficiente")
    public void removerEstoqueInsuficiente() {
        Produto produto = produtoService.cadastrar(novoCadastro());
        produtoService.removerEstoque(produto.getUuid(), 99);
    }

    @Test
    public void inativar() {
        Produto produto = produtoService.cadastrar(novoCadastro());
        Produto inativado = produtoService.inativar(produto.getUuid());

        assertThat(inativado.getStatus()).isEqualTo(Status.INATIVO);
    }

    @Test
    public void listarAtivos() {
        Produto produto = produtoService.cadastrar(novoCadastro());
        assertThat(produtoService.listarAtivos())
                .anyMatch(p -> p.getUuid().equals(produto.getUuid()));
    }

    @Test
    public void listarPorCategoria() {
        Produto produto = produtoService.cadastrar(novoCadastro());
        assertThat(produtoService.listarPorCategoria(CategoriaProduto.BEBIDA))
                .anyMatch(p -> p.getUuid().equals(produto.getUuid()));
    }

    @Test
    public void listarComEstoque() {
        Produto produto = produtoService.cadastrar(novoCadastro());
        assertThat(produtoService.listarComEstoque())
                .anyMatch(p -> p.getUuid().equals(produto.getUuid()));
    }

    @Test
    public void listarComEstoqueNaoRetornaZerado() {
        Produto produto = produtoService.cadastrar(
                new ProdutoCadastroRequest("Produto Sem Estoque", new BigDecimal("10.00"), 0,
                        CategoriaProduto.OUTRO, null));
        assertThat(produtoService.listarComEstoque())
                .noneMatch(p -> p.getUuid().equals(produto.getUuid()));
    }
}
