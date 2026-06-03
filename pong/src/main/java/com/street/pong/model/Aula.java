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
@Table(name = "aula", schema = "PONG")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Aula extends UuidEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uuid_professor")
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
        this.professor = professor;
        this.dataHora = dataHora;
        this.duracaoMinutos = duracaoMinutos;
        this.capacidade = capacidade;
        this.status = Status.ATIVO;
    }

    public void atribuirProfessor(Usuario professor) {
        this.professor = professor;
    }

    public void reagendar(LocalDateTime novaData) {
        this.dataHora = novaData;
    }

    public void cancelar() {
        this.status = Status.INATIVO;
    }

    public void adicionarDescricao(String descricao) {
        this.descricao = descricao;
    }
}
