package com.street.pong.model;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.regex.Pattern;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Email {

    private String endereco;

    private boolean isValido(String email) {
        return Pattern
                .compile("^[A-Za-z0-9+_.-]+@(.+)$")
                .matcher(email)
                .matches();
    }

    public Email(String endereco) {
        if (!isValido(endereco)) {
            throw new IllegalArgumentException("E-mail inválido");
        }
        this.endereco = endereco;
    }
}
