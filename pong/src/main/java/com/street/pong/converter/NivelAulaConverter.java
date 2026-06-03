package com.street.pong.converter;

import com.street.pong.enums.NivelAula;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class NivelAulaConverter implements AttributeConverter<NivelAula, String> {

    @Override
    public String convertToDatabaseColumn(NivelAula nivelAula) {
        if (nivelAula == null) {
            return null;
        }

        return nivelAula.getCodigo();
    }

    @Override
    public NivelAula convertToEntityAttribute(String codigo) {
        return NivelAula.of(codigo);
    }
}
