package com.street.pong.validator.usuario;

import com.street.pong.exception.EntidadeNaoEncontradaException;
import com.street.pong.exception.PreCondicaoFalhouException;
import com.street.pong.model.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioValidator {
    public void validateUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new EntidadeNaoEncontradaException("Usuário", true);
        }
    }

    public void validateNovoUsuario(Usuario usuario) {
        if (usuario != null) {
            throw new PreCondicaoFalhouException("Já existe usuário com este e-mail.");
        }
    }
}
