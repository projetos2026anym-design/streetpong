package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class StatusTest {

    @Test
    public void values() {
        assertThat(Status.values()).hasSize(4);
    }

    @Test
    public void of() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(Status.of(null)).isNull();
            s.assertThat(Status.of("")).isNull();
            s.assertThat(Status.of("B")).isEqualTo(Status.BLOQUEADO);
        });
    }

    @Test(expectedExceptions = EnumInvalidoException.class,
    expectedExceptionsMessageRegExp = "Status inválido: T")
    public void ofThrows() {
        Status.of("T");
    }

    @Test
    public void ativoInativo() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(Status.ATIVO.ativoInativo()).isEqualTo(Status.INATIVO);
            s.assertThat(Status.INATIVO.ativoInativo()).isEqualTo(Status.ATIVO);
            s.assertThat(Status.EXCLUIDO.ativoInativo()).isEqualTo(Status.ATIVO);
            s.assertThat(Status.BLOQUEADO.ativoInativo()).isEqualTo(Status.ATIVO);
        });
    }

    @Test
    public void isExcluido() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(Status.EXCLUIDO.isExcluido()).isTrue();
            s.assertThat(Status.INATIVO.isExcluido()).isFalse();
            s.assertThat(Status.ATIVO.isExcluido()).isFalse();
            s.assertThat(Status.BLOQUEADO.isExcluido()).isFalse();
        });
    }

    @Test
    public void isBloqueado() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(Status.BLOQUEADO.isBloqueado()).isTrue();
            s.assertThat(Status.INATIVO.isBloqueado()).isFalse();
            s.assertThat(Status.ATIVO.isBloqueado()).isFalse();
            s.assertThat(Status.EXCLUIDO.isBloqueado()).isFalse();

        });
    }

}