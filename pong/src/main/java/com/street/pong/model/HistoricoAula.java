package com.street.pong.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "historico_aula",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_historico_aula_aula_aluno",
                columnNames = {"uuid_aula", "uuid_aluno"}
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HistoricoAula extends UuidEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uuid_aula", nullable = false)
    private Aula aula;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uuid_aluno", nullable = false)
    private Usuario aluno;

    @Column(nullable = false)
    private boolean presente;

    @Column(length = 500)
    private String observacao;

    public HistoricoAula(Aula aula, Usuario aluno) {
        if (aula == null) throw new IllegalArgumentException("Aula é obrigatória");
        if (aluno == null) throw new IllegalArgumentException("Aluno é obrigatório");

        this.aula = aula;
        this.aluno = aluno;
        this.presente = false;
    }

    public void confirmarPresenca() {
        this.presente = true;
    }

    public void registrarFalta() {
        this.presente = false;
    }

    public void adicionarObservacao(String observacao) {
        this.observacao = observacao;
    }
}
