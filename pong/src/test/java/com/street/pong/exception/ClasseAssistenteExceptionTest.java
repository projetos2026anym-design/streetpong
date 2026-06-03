package com.street.pong.exception;

import org.testng.annotations.Test;

public class ClasseAssistenteExceptionTest {

    @Test(expectedExceptions = ClasseAssistenteException.class,
            expectedExceptionsMessageRegExp = "Classe de Utils não instancie, use Classe\\.metodo")
    public void classeAssistenteException() {
        throw new ClasseAssistenteException();
    }
}
