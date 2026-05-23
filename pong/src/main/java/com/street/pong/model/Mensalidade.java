package com.street.pong.model;

import com.street.pong.enums.StatusMensalidade;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "mensalidade")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Mensalidade extends UuidEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uuid_usuario", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "mes_referencia", nullable = false)
    private int mesReferencia;

    @Column(name = "ano_referencia", nullable = false)
    private int anoReferencia;

    @Column(name = "data_vencimento", nullable = false)
    private LocalDate dataVencimento;

    @Column(name = "data_pagamento")
    private LocalDate dataPagamento;

    @Column(nullable = false, length = StatusMensalidade.MAX_LENGTH)
    private StatusMensalidade status;

    @Column(length = 500)
    private String observacao;

    public Mensalidade(Usuario usuario, BigDecimal valor, int mesReferencia, int anoReferencia, LocalDate dataVencimento) {
        if (usuario == null) throw new IllegalArgumentException("Usuário é obrigatório");
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Valor inválido");
        if (mesReferencia < 1 || mesReferencia > 12) throw new IllegalArgumentException("Mês de referência inválido");
        if (anoReferencia < 2000) throw new IllegalArgumentException("Ano de referência inválido");
        if (dataVencimento == null) throw new IllegalArgumentException("Data de vencimento é obrigatória");

        this.usuario = usuario;
        this.valor = valor;
        this.mesReferencia = mesReferencia;
        this.anoReferencia = anoReferencia;
        this.dataVencimento = dataVencimento;
        this.status = StatusMensalidade.PENDENTE;
    }

    public void registrarPagamento(LocalDate dataPagamento) {
        if (dataPagamento == null) throw new IllegalArgumentException("Data de pagamento é obrigatória");
        this.dataPagamento = dataPagamento;
        this.status = StatusMensalidade.PAGO;
    }

    public void marcarAtrasado() {
        if (this.status != StatusMensalidade.PENDENTE) throw new IllegalStateException("Somente mensalidades pendentes podem ser marcadas como atrasadas");
        this.status = StatusMensalidade.ATRASADO;
    }

    public void cancelar() {
        this.status = StatusMensalidade.CANCELADO;
    }

    public void adicionarObservacao(String observacao) {
        this.observacao = observacao;
    }
}
