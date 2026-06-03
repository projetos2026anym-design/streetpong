package com.street.pong.dto.aula;

import com.street.pong.enums.Status;
import com.street.pong.model.Aula;

import java.time.LocalDateTime;
import java.util.UUID;

public record AulaResponse(
        UUID uuid,
        LocalDateTime dataHora,
        int duracaoMinutos,
        int capacidade,
        Status status,
        String descricao,
        UUID professorUuid,
        String professorNome
) {
    public static AulaResponse of(Aula aula) {
        return new AulaResponse(
                aula.getUuid(),
                aula.getDataHora(),
                aula.getDuracaoMinutos(),
                aula.getCapacidade(),
                aula.getStatus(),
                aula.getDescricao(),
                aula.getProfessor() != null ? aula.getProfessor().getUuid() : null,
                aula.getProfessor() != null ? aula.getProfessor().getNome() : null
        );
    }
}
