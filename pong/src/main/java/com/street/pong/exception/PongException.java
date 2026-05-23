package com.street.pong.exception;

import com.street.pong.config.exception.ExceptionType;
import lombok.Getter;

import java.io.Serial;

@Getter
public class PongException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final ExceptionType exceptionType;
    private final String contextToken;

    public PongException(String s, ExceptionType exceptionType, String contextToken) {
        super(s);
        this.exceptionType = exceptionType;
        this.contextToken = contextToken;
    }
}
