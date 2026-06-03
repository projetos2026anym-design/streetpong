package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;
import org.testng.annotations.Test;

public class PageOptionsExceptionTest {

    @Test(expectedExceptions = PageOptionsException.class,
            expectedExceptionsMessageRegExp = "Opções de paginação inválidas")
    public void pageOptionsException() {
        throw new PageOptionsException("Opções de paginação inválidas", ExceptionType.ERROR);
    }
}
