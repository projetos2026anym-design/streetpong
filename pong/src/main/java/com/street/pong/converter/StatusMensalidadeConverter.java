package com.street.pong.converter;

import com.street.pong.enums.StatusMensalidade;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class StatusMensalidadeConverter implements AttributeConverter<StatusMensalidade, String> {

    @Override
    public String convertToDatabaseColumn(StatusMensalidade status) {
        if (status == null) {
            return null;
        }
        return status.getCodigo();
    }

    @Override
    public StatusMensalidade convertToEntityAttribute(String codigo) {
        return StatusMensalidade.of(codigo);
    }
}
