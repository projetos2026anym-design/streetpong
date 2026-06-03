package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;
import org.testng.annotations.Test;

public class UsuarioSemPermissaoExceptionTest {

    @Test(expectedExceptions = UsuarioSemPermissaoException.class,
            expectedExceptionsMessageRegExp = "Usuário sem permissão")
    public void usuarioSemPermissaoException() {
        throw new UsuarioSemPermissaoException("Usuário sem permissão", ExceptionType.ERROR);
    }
}
