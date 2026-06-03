package com.street.pong.validator.usuario;

import com.street.pong.enums.TipoUsuario;
import com.street.pong.exception.EntidadeNaoEncontradaException;
import com.street.pong.exception.PreCondicaoFalhouException;
import com.street.pong.model.Usuario;
import org.testng.annotations.Test;

public class UsuarioValidatorTest {

    private final UsuarioValidator usuarioValidator = new UsuarioValidator();

    private final Usuario usuario = new Usuario(
            "André Franco",
            "11085139999",
            "andre.franco@peon.moda",
            TipoUsuario.ADMIN,
            "Teste@123",
            null);

    @Test
    public void validateUsuario() {
        usuarioValidator.validateUsuario(usuario);
    }

    @Test(expectedExceptions = EntidadeNaoEncontradaException.class,
            expectedExceptionsMessageRegExp = "Usuário não encontrado.")
    public void validateUsuario_null() {
        usuarioValidator.validateUsuario(null);
    }

    @Test
    public void validateNovoUsuario() {
        usuarioValidator.validateNovoUsuario(null);
    }

    @Test(expectedExceptions = PreCondicaoFalhouException.class,
            expectedExceptionsMessageRegExp = "Já existe usuário com este e-mail.")
    public void validateNovoUsuario_null() {
        usuarioValidator.validateNovoUsuario(usuario);
    }

}