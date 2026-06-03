package com.street.pong.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

public record UsuarioCadastroRequest(
        @NotBlank(message = "Campo cpf é obrigatório")
        @CPF(message = "Número de CPF inválido.")
        String cpf,

        @NotBlank(message = "Campo email é obrigatório")
        @Email
        String email,

        @Pattern(
                regexp = "^\\S+(\\s+\\S+)+$",
                message = "Nome deve conter pelo menos nome e sobrenome")
        String nome,

        @NotBlank(message = "Campo senha é obrigatório")
        @Size(min = 8, message = "Senha deve ter no mínimo 8 caracteres")
        String senha,

        String telefone
) {
}
