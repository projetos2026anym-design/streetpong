package com.street.pong.converter;

import com.street.pong.enums.CategoriaProduto;
import com.street.pong.exception.EnumInvalidoException;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

public class CategoriaProdutoConverterTest {

    private final CategoriaProdutoConverter converter = new CategoriaProdutoConverter();

    @Test
    public void convertToDatabaseColumn() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(converter.convertToDatabaseColumn(null)).isNull();
            s.assertThat(converter.convertToDatabaseColumn(CategoriaProduto.BEBIDA)).isEqualTo("B");
            s.assertThat(converter.convertToDatabaseColumn(CategoriaProduto.MATERIAL)).isEqualTo("M");
            s.assertThat(converter.convertToDatabaseColumn(CategoriaProduto.OUTRO)).isEqualTo("O");
        });
    }

    @Test
    public void convertToEntityAttribute() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(converter.convertToEntityAttribute(null)).isNull();
            s.assertThat(converter.convertToEntityAttribute("B")).isEqualTo(CategoriaProduto.BEBIDA);
            s.assertThat(converter.convertToEntityAttribute("M")).isEqualTo(CategoriaProduto.MATERIAL);
            s.assertThat(converter.convertToEntityAttribute("O")).isEqualTo(CategoriaProduto.OUTRO);
        });
    }

    @Test(expectedExceptions = EnumInvalidoException.class,
            expectedExceptionsMessageRegExp = "CategoriaProduto inválida: X")
    public void convertToEntityAttributeCodigoInvalido() {
        converter.convertToEntityAttribute("X");
    }
}
