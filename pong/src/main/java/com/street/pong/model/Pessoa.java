package com.street.pong.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Pessoa extends UuidEntity {

    private String nome;

    private Email email;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "endereco_id", nullable = false)
    private Endereco endereco;

    @Embedded
    private Cpf cpf;

    private LocalDateTime dataNascimento;

    @OneToOne
    @JoinColumn(name = "telefone_id")
    private Telefone telefone;

    public Pessoa(String nome, Email email, Endereco endereco, Cpf cpf, LocalDateTime dataNascimento, Telefone telefone) {
        this.nome = nome;
        this.email = email;
        this.endereco = endereco;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.telefone = telefone;
    }
}
