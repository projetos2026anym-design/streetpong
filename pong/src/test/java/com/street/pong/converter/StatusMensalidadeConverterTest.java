package com.street.pong.converter;

import com.street.pong.enums.StatusMensalidade;
import com.street.pong.exception.EnumInvalidoException;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

public class StatusMensalidadeConverterTest {

    private final StatusMensalidadeConverter converter = new StatusMensalidadeConverter();

    @Test
    public void convertToDatabaseColumn() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(converter.convertToDatabaseColumn(null)).isNull();
            s.assertThat(converter.convertToDatabaseColumn(StatusMensalidade.PENDENTE)).isEqualTo("P");
            s.assertThat(converter.convertToDatabaseColumn(StatusMensalidade.PAGO)).isEqualTo("G");
            s.assertThat(converter.convertToDatabaseColumn(StatusMensalidade.ATRASADO)).isEqualTo("T");
            s.assertThat(converter.convertToDatabaseColumn(StatusMensalidade.CANCELADO)).isEqualTo("C");
        });
    }

    @Test
    public void convertToEntityAttribute() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(converter.convertToEntityAttribute(null)).isNull();
            s.assertThat(converter.convertToEntityAttribute("P")).isEqualTo(StatusMensalidade.PENDENTE);
            s.assertThat(converter.convertToEntityAttribute("G")).isEqualTo(StatusMensalidade.PAGO);
            s.assertThat(converter.convertToEntityAttribute("T")).isEqualTo(StatusMensalidade.ATRASADO);
            s.assertThat(converter.convertToEntityAttribute("C")).isEqualTo(StatusMensalidade.CANCELADO);
        });
    }

    @Test(expectedExceptions = EnumInvalidoException.class,
            expectedExceptionsMessageRegExp = "StatusMensalidade inválido: X")
    public void convertToEntityAttributeCodigoInvalido() {
        converter.convertToEntityAttribute("X");
    }
}
