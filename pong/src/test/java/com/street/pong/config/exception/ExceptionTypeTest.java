package com.street.pong.config.exception;

import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ExceptionTypeTest {

    @Test
    public void values() {
        assertThat(ExceptionType.values()).hasSize(2);
    }

    @Test
    public void titulos() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(ExceptionType.ERROR.getTitulo()).isEqualTo("ERRO");
            s.assertThat(ExceptionType.VALIDATION.getTitulo()).isEqualTo("VALIDAÇÃO");
        });
    }
}
