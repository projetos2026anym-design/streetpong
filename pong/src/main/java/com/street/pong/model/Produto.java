package com.street.pong.model;

import com.street.pong.enums.CategoriaProduto;
import com.street.pong.enums.Status;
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

    public Produto(String nome, BigDecimal preco, int estoque, CategoriaProduto categoria) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("Nome do produto é obrigatório");
        if (preco == null || preco.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Preço inválido");
        if (estoque < 0) throw new IllegalArgumentException("Estoque não pode ser negativo");
        if (categoria == null) throw new IllegalArgumentException("Categoria é obrigatória");

        this.nome = nome;
        this.preco = preco;
        this.estoque = estoque;
        this.categoria = categoria;
        this.status = Status.ATIVO;
    }

    public void atualizarPreco(BigDecimal novoPreco) {
        if (novoPreco == null || novoPreco.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Preço inválido");
        this.preco = novoPreco;
    }

    public void adicionarEstoque(int quantidade) {
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        this.estoque += quantidade;
    }

    public void removerEstoque(int quantidade) {
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        if (this.estoque < quantidade) throw new IllegalStateException("Estoque insuficiente");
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
