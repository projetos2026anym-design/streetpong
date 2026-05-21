package com.street.pong.model.usuario;

import com.street.pong.enums.Status;
import com.street.pong.model.abstract_entities.UuidEntity;
import com.street.pong.model.cpf.Cpf;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "usuario",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_usuario_cpf",
                        columnNames = "cpf"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Usuario extends UuidEntity {

    @Column(nullable = false, length = 150)
    private String nome;

    @Embedded
    @AttributeOverride(
            name = "numero",
            column = @Column(name = "cpf", nullable = false, length = 14)
    )
    private Cpf cpf;

    @Column(nullable = false, length = Status.MAX_LENGTH)
    private Status status;

    public Usuario(String nome, Cpf cpf) {
        validarNome(nome);
        validarCpf(cpf);

        this.nome = nome;
        this.cpf = cpf;
        this.status = Status.ATIVO;
    }

    public void alterarNome(String nome) {
        validarNome(nome);
        this.nome = nome;
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void bloquear() {
        this.status = Status.BLOQUEADO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
    }

    public void excluir() {
        this.status = Status.EXCLUIDO;
    }

    private void validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do usuário é obrigatório");
        }
    }

    private void validarCpf(Cpf cpf) {
        if (cpf == null) {
            throw new IllegalArgumentException("CPF do usuário é obrigatório");
        }
    }
}