package com.street.pong.converter;

import com.street.pong.enums.Status;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class StatusConverter implements AttributeConverter<Status, String> {

    @Override
    public String convertToDatabaseColumn(Status status) {
        if (status == null) {
            return null;
        }

        return status.getCodigo();
    }

    @Override
    public Status convertToEntityAttribute(String codigo) {
        return Status.of(codigo);
    }
}
