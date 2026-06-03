package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class StatusMensalidadeTest {

    @Test
    public void values() {
        assertThat(StatusMensalidade.values()).hasSize(4);
    }

    @Test
    public void of() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(StatusMensalidade.of(null)).isNull();
            s.assertThat(StatusMensalidade.of("  ")).isNull();
            s.assertThat(StatusMensalidade.of("P")).isEqualTo(StatusMensalidade.PENDENTE);
        });
    }

    @Test(expectedExceptions = EnumInvalidoException.class,
            expectedExceptionsMessageRegExp = "StatusMensalidade inválido: X")
    public void ofThrows() {
        StatusMensalidade.of("X");
    }

    @Test
    public void isPago() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(StatusMensalidade.PAGO.isPago()).isTrue();
            s.assertThat(StatusMensalidade.PENDENTE.isPago()).isFalse();
            s.assertThat(StatusMensalidade.ATRASADO.isPago()).isFalse();
            s.assertThat(StatusMensalidade.CANCELADO.isPago()).isFalse();
        });
    }

    @Test
    public void isPendente() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(StatusMensalidade.PENDENTE.isPendente()).isTrue();
            s.assertThat(StatusMensalidade.PAGO.isPendente()).isFalse();
            s.assertThat(StatusMensalidade.ATRASADO.isPendente()).isFalse();
            s.assertThat(StatusMensalidade.CANCELADO.isPendente()).isFalse();
        });
    }
}
