package com.street.pong.exception;

import org.testng.annotations.Test;

public class EntidadeNaoEncontradaExceptionTest {

    @Test(expectedExceptions = EntidadeNaoEncontradaException.class,
            expectedExceptionsMessageRegExp = "Usuário não encontrado\\.")
    public void entidadeNaoEncontradaMasculino() {
        throw new EntidadeNaoEncontradaException("Usuário", true);
    }

    @Test(expectedExceptions = EntidadeNaoEncontradaException.class,
            expectedExceptionsMessageRegExp = "Aula não encontrada\\.")
    public void entidadeNaoEncontradaFeminino() {
        throw new EntidadeNaoEncontradaException("Aula", false);
    }
}
