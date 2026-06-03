package com.street.pong.converter;

import com.street.pong.enums.TipoUsuario;
import com.street.pong.exception.EnumInvalidoException;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

public class TipoUsuarioConverterTest {

    private final TipoUsuarioConverter converter = new TipoUsuarioConverter();

    @Test
    public void convertToDatabaseColumn() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(converter.convertToDatabaseColumn(null)).isNull();
            s.assertThat(converter.convertToDatabaseColumn(TipoUsuario.ADMIN)).isEqualTo("A");
            s.assertThat(converter.convertToDatabaseColumn(TipoUsuario.ALUNO)).isEqualTo("L");
            s.assertThat(converter.convertToDatabaseColumn(TipoUsuario.PROFESSOR)).isEqualTo("P");
            s.assertThat(converter.convertToDatabaseColumn(TipoUsuario.FUNCIONARIO)).isEqualTo("F");
        });
    }

    @Test
    public void convertToEntityAttribute() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(converter.convertToEntityAttribute(null)).isNull();
            s.assertThat(converter.convertToEntityAttribute("A")).isEqualTo(TipoUsuario.ADMIN);
            s.assertThat(converter.convertToEntityAttribute("L")).isEqualTo(TipoUsuario.ALUNO);
            s.assertThat(converter.convertToEntityAttribute("P")).isEqualTo(TipoUsuario.PROFESSOR);
            s.assertThat(converter.convertToEntityAttribute("F")).isEqualTo(TipoUsuario.FUNCIONARIO);
        });
    }

    @Test(expectedExceptions = EnumInvalidoException.class,
            expectedExceptionsMessageRegExp = "TipoUsuario inválido: X")
    public void convertToEntityAttributeCodigoInvalido() {
        converter.convertToEntityAttribute("X");
    }
}
