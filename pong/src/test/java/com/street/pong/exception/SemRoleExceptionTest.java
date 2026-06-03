package com.street.pong.exception;

import org.testng.annotations.Test;

public class SemRoleExceptionTest {

    @Test(expectedExceptions = SemRoleException.class,
            expectedExceptionsMessageRegExp = "Sem permissão de acesso")
    public void semRoleException() {
        throw new SemRoleException("Sem permissão de acesso", null);
    }
}
