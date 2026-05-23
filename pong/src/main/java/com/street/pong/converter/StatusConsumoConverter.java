package com.street.pong.converter;

import com.street.pong.enums.StatusConsumo;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class StatusConsumoConverter implements AttributeConverter<StatusConsumo, String> {

    @Override
    public String convertToDatabaseColumn(StatusConsumo status) {
        if (status == null) {
            return null;
        }
        return status.getCodigo();
    }

    @Override
    public StatusConsumo convertToEntityAttribute(String codigo) {
        return StatusConsumo.of(codigo);
    }
}
