package com.street.pong.exception;

import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ErroArmazenamentoExceptionTest {

    @Test(expectedExceptions = ErroArmazenamentoException.class,
            expectedExceptionsMessageRegExp = "Erro ao salvar arquivo")
    public void erroArmazenamentoException() {
        RuntimeException causa = new RuntimeException("disco cheio");
        throw new ErroArmazenamentoException("Erro ao salvar arquivo", causa);
    }

    @Test
    public void preservaCausa() {
        RuntimeException causa = new RuntimeException("disco cheio");
        ErroArmazenamentoException ex = new ErroArmazenamentoException("Erro ao salvar arquivo", causa);
        assertThat(ex.getCause()).isEqualTo(causa);
    }
}
