package com.street.pong.model;

import com.street.pong.enums.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "aula")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Aula extends UuidEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uuid_professor", nullable = false)
    private Usuario professor;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(name = "duracao_minutos", nullable = false)
    private int duracaoMinutos;

    @Column(nullable = false)
    private int capacidade;

    @Column(nullable = false, length = Status.MAX_LENGTH)
    private Status status;

    @Column(length = 200)
    private String descricao;

    public Aula(Usuario professor, LocalDateTime dataHora, int duracaoMinutos, int capacidade) {
        if (professor == null) throw new IllegalArgumentException("Professor é obrigatório");
        if (dataHora == null) throw new IllegalArgumentException("Data/hora é obrigatória");
        if (duracaoMinutos <= 0) throw new IllegalArgumentException("Duração deve ser maior que zero");
        if (capacidade <= 0) throw new IllegalArgumentException("Capacidade deve ser maior que zero");

        this.professor = professor;
        this.dataHora = dataHora;
        this.duracaoMinutos = duracaoMinutos;
        this.capacidade = capacidade;
        this.status = Status.ATIVO;
    }

    public void reagendar(LocalDateTime novaDataHora) {
        if (novaDataHora == null) throw new IllegalArgumentException("Nova data/hora é obrigatória");
        this.dataHora = novaDataHora;
    }

    public void cancelar() {
        this.status = Status.INATIVO;
    }

    public void adicionarDescricao(String descricao) {
        this.descricao = descricao;
    }
}
