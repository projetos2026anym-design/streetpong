package com.street.pong.converter;

import com.street.pong.enums.SimNao;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SimNaoConverter implements AttributeConverter<SimNao, String> {

    @Override
    public String convertToDatabaseColumn(SimNao simNao) {
        if (simNao == null) {
            return null;
        }

        return simNao.getCodigo();
    }

    @Override
    public SimNao convertToEntityAttribute(String codigo) {
        return SimNao.of(codigo);
    }
}
