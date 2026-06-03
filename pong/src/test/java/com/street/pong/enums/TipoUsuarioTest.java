package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class TipoUsuarioTest {

    @Test
    public void values() {
        assertThat(TipoUsuario.values()).hasSize(4);
    }

    @Test
    public void of() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(TipoUsuario.of(null)).isNull();
            s.assertThat(TipoUsuario.of("  ")).isNull();
            s.assertThat(TipoUsuario.of("A")).isEqualTo(TipoUsuario.ADMIN);
        });
    }

    @Test(expectedExceptions = EnumInvalidoException.class,
            expectedExceptionsMessageRegExp = "TipoUsuario inválido: X")
    public void ofThrows() {
        TipoUsuario.of("X");
    }
}
