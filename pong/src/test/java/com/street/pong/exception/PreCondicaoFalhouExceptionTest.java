package com.street.pong.exception;

import org.testng.annotations.Test;

public class PreCondicaoFalhouExceptionTest {

    @Test(expectedExceptions = PreCondicaoFalhouException.class,
            expectedExceptionsMessageRegExp = "Pré-condição falhou")
    public void preCondicaoFalhouException() {
        throw new PreCondicaoFalhouException("Pré-condição falhou");
    }
}
