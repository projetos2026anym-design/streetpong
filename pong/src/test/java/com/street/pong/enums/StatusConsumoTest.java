package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class StatusConsumoTest {

    @Test
    public void values() {
        assertThat(StatusConsumo.values()).hasSize(3);
    }

    @Test
    public void of() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(StatusConsumo.of(null)).isNull();
            s.assertThat(StatusConsumo.of("  ")).isNull();
            s.assertThat(StatusConsumo.of("P")).isEqualTo(StatusConsumo.PENDENTE);
        });
    }

    @Test(expectedExceptions = EnumInvalidoException.class,
            expectedExceptionsMessageRegExp = "StatusConsumo inválido: X")
    public void ofThrows() {
        StatusConsumo.of("X");
    }

    @Test
    public void isPago() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(StatusConsumo.PAGO.isPago()).isTrue();
            s.assertThat(StatusConsumo.PENDENTE.isPago()).isFalse();
            s.assertThat(StatusConsumo.CANCELADO.isPago()).isFalse();
        });
    }
}
