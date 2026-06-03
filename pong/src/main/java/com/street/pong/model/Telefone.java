package com.street.pong.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "telefone",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_telefone_ddd_numero",
                columnNames = {"ddd", "numero"}
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Telefone extends UuidEntity {

    @Column(nullable = false, length = 2)
    private String ddd;

    @Column(nullable = false, length = 9)
    private String numero;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    public Telefone(String ddd, String numero, Usuario usuario) {
        this.ddd = ddd;
        this.numero = numero;
        this.usuario = usuario;
    }

    public String formatado() {
        return String.format("(%s) %s", ddd, numero);
    }
}
