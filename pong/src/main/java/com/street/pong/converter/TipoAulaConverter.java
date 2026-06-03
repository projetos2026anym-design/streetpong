package com.street.pong.converter;

import com.street.pong.enums.TipoAula;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TipoAulaConverter implements AttributeConverter<TipoAula, String> {

    @Override
    public String convertToDatabaseColumn(TipoAula tipoAula) {
        if (tipoAula == null) {
            return null;
        }

        return tipoAula.getCodigo();
    }

    @Override
    public TipoAula convertToEntityAttribute(String codigo) {
        return TipoAula.of(codigo);
    }
}
