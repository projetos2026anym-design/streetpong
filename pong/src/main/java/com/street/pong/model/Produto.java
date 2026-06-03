package com.street.pong.model;

import com.street.pong.dto.produto.ProdutoCadastroRequest;
import com.street.pong.enums.CategoriaProduto;
import com.street.pong.enums.Status;
import com.street.pong.exception.PreCondicaoFalhouException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "produto")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Produto extends UuidEntity {

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(nullable = false)
    private int estoque;

    @Column(nullable = false, length = CategoriaProduto.MAX_LENGTH)
    private CategoriaProduto categoria;

    @Column(nullable = false, length = Status.MAX_LENGTH)
    private Status status;

    @Column(length = 300)
    private String descricao;

    private Produto(ProdutoCadastroRequest request) {
        this.nome = request.nome();
        this.preco = request.preco();
        this.estoque = request.estoque();
        this.categoria = request.categoria();
        this.descricao = request.descricao();
        this.status = Status.ATIVO;
    }

    public static Produto of(ProdutoCadastroRequest request) {
        return new Produto(request);
    }

    public void atualizarPreco(BigDecimal novoPreco) {
        this.preco = novoPreco;
    }

    public void adicionarEstoque(int quantidade) {
        this.estoque += quantidade;
    }

    public void removerEstoque(int quantidade) {
        if (this.estoque < quantidade) throw new PreCondicaoFalhouException("Estoque insuficiente");
        this.estoque -= quantidade;
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
    }

    public void adicionarDescricao(String descricao) {
        this.descricao = descricao;
    }
}
