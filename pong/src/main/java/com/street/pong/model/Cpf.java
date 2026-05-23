package com.street.pong.model;

import com.street.pong.exception.ConditionFailedException;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Cpf {

    private String numero;

    private boolean isValido(String cpf) {
        cpf = cpf.replaceAll("\\D", "");
        return cpf.length() == 11;
    }

    public Cpf(String numero) {
        if (numero == null) {
            throw new ConditionFailedException("Cpf sem digitos");
        }
        if (!isValido(numero)) {
            throw new ConditionFailedException("CPF inválido");
        }
        this.numero = numero;
    }
}
