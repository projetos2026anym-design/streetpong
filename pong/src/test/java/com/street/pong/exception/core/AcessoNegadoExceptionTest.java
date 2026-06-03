package com.street.pong.exception.core;

import com.street.pong.exception.SemRoleException;
import org.testng.annotations.Test;

public class AcessoNegadoExceptionTest {

    @Test(expectedExceptions = AcessoNegadoException.class)
    public void semRoleExceptionIsAcessoNegadoException() {
        throw new SemRoleException("Testando AcessoNegadoException", null);
    }
}
