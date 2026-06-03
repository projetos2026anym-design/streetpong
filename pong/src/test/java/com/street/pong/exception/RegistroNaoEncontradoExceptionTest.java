package com.street.pong.exception;

import org.testng.annotations.Test;

public class RegistroNaoEncontradoExceptionTest {

    @Test(expectedExceptions = RegistroNaoEncontradoException.class,
            expectedExceptionsMessageRegExp = "Registro não encontrado")
    public void registroNaoEncontradoException() {
        throw new RegistroNaoEncontradoException("Registro não encontrado");
    }
}
