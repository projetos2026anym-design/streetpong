package com.street.pong.enums;

import com.street.pong.exception.EnumInvalidoException;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class CategoriaProdutoTest {

    @Test
    public void values() {
        assertThat(CategoriaProduto.values().length).isEqualTo(3);
    }

    @Test
    public void of() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(CategoriaProduto.of(null)).isNull();
            s.assertThat(CategoriaProduto.of("  ")).isNull();
            s.assertThat(CategoriaProduto.of("B")).isEqualTo(CategoriaProduto.BEBIDA);
        });
    }

    @Test(expectedExceptions = EnumInvalidoException.class,
            expectedExceptionsMessageRegExp = "CategoriaProduto inválida: T")
    public void ofThrows() {
        CategoriaProduto.of("T");
    }

}