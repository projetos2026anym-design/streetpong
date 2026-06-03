package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;
import org.testng.annotations.Test;

public class DadosInvalidosExceptionTest {

    @Test(expectedExceptions = DadosInvalidosException.class,
            expectedExceptionsMessageRegExp = "Dados inválidos")
    public void dadosInvalidosException() {
        throw new DadosInvalidosException("Dados inválidos");
    }

    @Test(expectedExceptions = DadosInvalidosException.class,
            expectedExceptionsMessageRegExp = "Dados inválidos")
    public void dadosInvalidosExceptionComExceptionType() {
        throw new DadosInvalidosException("Dados inválidos", ExceptionType.ERROR);
    }

    @Test(expectedExceptions = DadosInvalidosException.class,
            expectedExceptionsMessageRegExp = "Dados inválidos")
    public void dadosInvalidosExceptionComContextToken() {
        throw new DadosInvalidosException("Dados inválidos", ExceptionType.ERROR, "token-ctx");
    }
}
