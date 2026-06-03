package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;
import com.street.pong.exception.core.PongException;
import lombok.Getter;

import java.io.Serial;

@Getter
public class SemTokenException extends PongException {

    @Serial
    private static final long serialVersionUID = 8191019741431872859L;

    public SemTokenException(String message, ExceptionType exceptionType) {
        super(message, exceptionType);
    }
}
