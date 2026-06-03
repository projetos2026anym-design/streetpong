package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class SemPermissaoExceptionTest {

    @Test(expectedExceptions = SemPermissaoException.class,
    expectedExceptionsMessageRegExp = "Testando SemPermissaoException")
    public void SemPermissaoException() {
        throw new SemPermissaoException("Testando SemPermissaoException", ExceptionType.ERROR);
    }

}