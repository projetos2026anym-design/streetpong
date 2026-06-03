package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;
import com.street.pong.exception.core.PongException;

import java.io.Serial;

public class ClasseAssistenteException extends PongException {
    @Serial
    private static final long serialVersionUID = 1L;

    public ClasseAssistenteException() {
        super("Classe de Utils não instancie, use Classe.metodo", ExceptionType.ERROR);
    }
}
