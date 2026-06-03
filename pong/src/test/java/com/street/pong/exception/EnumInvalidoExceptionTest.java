package com.street.pong.exception;

import org.testng.annotations.Test;

public class EnumInvalidoExceptionTest {

    @Test(expectedExceptions = EnumInvalidoException.class,
            expectedExceptionsMessageRegExp = "Status inválido: X")
    public void enumInvalidoException() {
        throw new EnumInvalidoException("Status inválido: X");
    }
}
