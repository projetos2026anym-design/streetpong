package com.street.pong.dto.aula;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record AulaRequest(

        @NotNull(message = "Professor é obrigatório")
        UUID uuidProfessor,

        @NotNull(message = "Data e hora são obrigatórias")
        @Future(message = "Data e hora devem ser no futuro")
        LocalDateTime dataHora,

        @NotNull(message = "Duração é obrigatória")
        @Min(value = 1, message = "Duração deve ser maior que zero")
        Integer duracaoMinutos,

        @NotNull(message = "Capacidade é obrigatória")
        @Min(value = 1, message = "Capacidade deve ser maior que zero")
        Integer capacidade
) {
}
