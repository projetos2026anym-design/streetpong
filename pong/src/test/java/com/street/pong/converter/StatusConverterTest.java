package com.street.pong.converter;

import com.street.pong.enums.Status;
import com.street.pong.exception.EnumInvalidoException;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class StatusConverterTest {

    private final StatusConverter converter = new StatusConverter();

    @Test
    public void convertToDatabaseColumn() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(converter.convertToDatabaseColumn(null)).isNull();
            s.assertThat(converter.convertToDatabaseColumn(Status.ATIVO)).isEqualTo("A");
            s.assertThat(converter.convertToDatabaseColumn(Status.BLOQUEADO)).isEqualTo("B");
            s.assertThat(converter.convertToDatabaseColumn(Status.INATIVO)).isEqualTo("I");
            s.assertThat(converter.convertToDatabaseColumn(Status.EXCLUIDO)).isEqualTo("E");
        });
    }

    @Test
    public void convertToEntityAttribute() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(converter.convertToEntityAttribute(null)).isNull();
            s.assertThat(converter.convertToEntityAttribute("A")).isEqualTo(Status.ATIVO);
            s.assertThat(converter.convertToEntityAttribute("B")).isEqualTo(Status.BLOQUEADO);
            s.assertThat(converter.convertToEntityAttribute("I")).isEqualTo(Status.INATIVO);
            s.assertThat(converter.convertToEntityAttribute("E")).isEqualTo(Status.EXCLUIDO);
        });
    }

    @Test(expectedExceptions = EnumInvalidoException.class,
            expectedExceptionsMessageRegExp = "Status inválido: X")
    public void convertToEntityAttributeCodigoInvalido() {
        converter.convertToEntityAttribute("X");
    }
}
