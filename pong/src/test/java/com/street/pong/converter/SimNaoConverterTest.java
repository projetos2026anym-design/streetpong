package com.street.pong.converter;

import com.street.pong.enums.SimNao;
import com.street.pong.exception.EnumInvalidoException;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

public class SimNaoConverterTest {

    private final SimNaoConverter converter = new SimNaoConverter();

    @Test
    public void convertToDatabaseColumn() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(converter.convertToDatabaseColumn(null)).isNull();
            s.assertThat(converter.convertToDatabaseColumn(SimNao.SIM)).isEqualTo("S");
            s.assertThat(converter.convertToDatabaseColumn(SimNao.NAO)).isEqualTo("N");
        });
    }

    @Test
    public void convertToEntityAttribute() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(converter.convertToEntityAttribute(null)).isNull();
            s.assertThat(converter.convertToEntityAttribute("S")).isEqualTo(SimNao.SIM);
            s.assertThat(converter.convertToEntityAttribute("N")).isEqualTo(SimNao.NAO);
        });
    }

    @Test(expectedExceptions = EnumInvalidoException.class,
            expectedExceptionsMessageRegExp = "SimNao inválido: X")
    public void convertToEntityAttributeCodigoInvalido() {
        converter.convertToEntityAttribute("X");
    }
}
