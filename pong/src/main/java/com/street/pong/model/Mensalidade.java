package com.street.pong.model;

import com.street.pong.enums.StatusMensalidade;
import com.street.pong.exception.PreCondicaoFalhouException;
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
        this.usuario = usuario;
        this.valor = valor;
        this.mesReferencia = mesReferencia;
        this.anoReferencia = anoReferencia;
        this.dataVencimento = dataVencimento;
        this.status = StatusMensalidade.PENDENTE;
    }

    public void registrarPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
        this.status = StatusMensalidade.PAGO;
    }

    public void marcarAtrasado() {
        if (this.status != StatusMensalidade.PENDENTE) throw new PreCondicaoFalhouException("Somente mensalidades pendentes podem ser marcadas como atrasadas");
        this.status = StatusMensalidade.ATRASADO;
    }

    public void cancelar() {
        this.status = StatusMensalidade.CANCELADO;
    }

    public void adicionarObservacao(String observacao) {
        this.observacao = observacao;
    }
}
