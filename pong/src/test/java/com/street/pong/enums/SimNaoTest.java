package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class SimNaoTest {

    @Test
    public void values() {
        assertThat(SimNao.values()).hasSize(2);
    }

    @Test
    public void of() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(SimNao.of(null)).isNull();
            s.assertThat(SimNao.of("   ")).isNull();
            s.assertThat(SimNao.of("N")).isEqualTo(SimNao.NAO);
            s.assertThat(SimNao.of(true)).isEqualTo(SimNao.SIM);
            s.assertThat(SimNao.of(false)).isEqualTo(SimNao.NAO);
        });
    }

    @Test(expectedExceptionsMessageRegExp = "SimNao inválido: T",
            expectedExceptions = EnumInvalidoException.class)
    public void ofThrows() {
        SimNao.of("T");
    }

    @Test
    public void toBoolean() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(SimNao.SIM.toBoolean()).isTrue();
            s.assertThat(SimNao.NAO.toBoolean()).isFalse();
        });
    }

}