package com.street.pong.converter;

import com.street.pong.enums.TipoUsuario;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TipoUsuarioConverter implements AttributeConverter<TipoUsuario, String> {

    @Override
    public String convertToDatabaseColumn(TipoUsuario tipo) {
        if (tipo == null) {
            return null;
        }
        return tipo.getCodigo();
    }

    @Override
    public TipoUsuario convertToEntityAttribute(String codigo) {
        return TipoUsuario.of(codigo);
    }
}
