package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;
import org.testng.annotations.Test;

public class SemTokenExceptionTest {

    @Test(expectedExceptions = SemTokenException.class,
            expectedExceptionsMessageRegExp = "Token não informado")
    public void semTokenException() {
        throw new SemTokenException("Token não informado", ExceptionType.ERROR);
    }
}
