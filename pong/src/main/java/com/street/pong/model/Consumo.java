package com.street.pong.model;

import com.street.pong.enums.StatusConsumo;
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
import java.time.LocalDateTime;

@Entity
@Table(name = "consumo")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Consumo extends UuidEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uuid_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uuid_produto", nullable = false)
    private Produto produto;

    @Column(nullable = false)
    private int quantidade;

    @Column(name = "valor_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorUnitario;

    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false, length = StatusConsumo.MAX_LENGTH)
    private StatusConsumo status;

    public Consumo(Usuario usuario, Produto produto, int quantidade) {
        if (usuario == null) throw new IllegalArgumentException("Usuário é obrigatório");
        if (produto == null) throw new IllegalArgumentException("Produto é obrigatório");
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero");

        this.usuario = usuario;
        this.produto = produto;
        this.quantidade = quantidade;
        this.valorUnitario = produto.getPreco();
        this.valorTotal = produto.getPreco().multiply(BigDecimal.valueOf(quantidade));
        this.dataHora = LocalDateTime.now();
        this.status = StatusConsumo.PENDENTE;
    }

    public void registrarPagamento() {
        this.status = StatusConsumo.PAGO;
    }

    public void cancelar() {
        if (this.status == StatusConsumo.PAGO) throw new IllegalStateException("Consumo já pago não pode ser cancelado");
        this.status = StatusConsumo.CANCELADO;
    }
}
