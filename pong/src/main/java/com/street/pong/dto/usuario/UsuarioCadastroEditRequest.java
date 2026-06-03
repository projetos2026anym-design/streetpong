package com.street.pong.dto.usuario;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioCadastroEditRequest(

        @NotBlank(message = "Campo nome é obrigatório")
        @Pattern(
                regexp = "^\\S+(\\s+\\S+)+$",
                message = "Nome deve conter pelo menos nome e sobrenome")
        String nome,

        @NotBlank(message = "Campo email é obrigatório")
        @Email(message = "E-mail inválido")
        String email,

        String telefone,

        @Size(min = 8, message = "Senha deve ter no mínimo 8 caracteres")
        String novaSenha,

        String confirmarSenha

) {

    @AssertTrue(message = "Nova senha e confirmar senha devem ser iguais")
    public boolean isSenhasIguais() {
        if (novaSenha == null && confirmarSenha == null) return true;
        if (novaSenha == null || confirmarSenha == null) return false;
        return novaSenha.equals(confirmarSenha);
    }
}
