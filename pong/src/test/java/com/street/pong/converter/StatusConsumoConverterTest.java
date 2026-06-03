package com.street.pong.converter;

import com.street.pong.enums.StatusConsumo;
import com.street.pong.exception.EnumInvalidoException;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

public class StatusConsumoConverterTest {

    private final StatusConsumoConverter converter = new StatusConsumoConverter();

    @Test
    public void convertToDatabaseColumn() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(converter.convertToDatabaseColumn(null)).isNull();
            s.assertThat(converter.convertToDatabaseColumn(StatusConsumo.PENDENTE)).isEqualTo("P");
            s.assertThat(converter.convertToDatabaseColumn(StatusConsumo.PAGO)).isEqualTo("G");
            s.assertThat(converter.convertToDatabaseColumn(StatusConsumo.CANCELADO)).isEqualTo("C");
        });
    }

    @Test
    public void convertToEntityAttribute() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(converter.convertToEntityAttribute(null)).isNull();
            s.assertThat(converter.convertToEntityAttribute("P")).isEqualTo(StatusConsumo.PENDENTE);
            s.assertThat(converter.convertToEntityAttribute("G")).isEqualTo(StatusConsumo.PAGO);
            s.assertThat(converter.convertToEntityAttribute("C")).isEqualTo(StatusConsumo.CANCELADO);
        });
    }

    @Test(expectedExceptions = EnumInvalidoException.class,
            expectedExceptionsMessageRegExp = "StatusConsumo inválido: X")
    public void convertToEntityAttributeCodigoInvalido() {
        converter.convertToEntityAttribute("X");
    }
}
