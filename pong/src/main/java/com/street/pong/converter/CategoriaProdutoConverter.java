package com.street.pong.converter;

import com.street.pong.enums.CategoriaProduto;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CategoriaProdutoConverter implements AttributeConverter<CategoriaProduto, String> {

    @Override
    public String convertToDatabaseColumn(CategoriaProduto categoria) {
        if (categoria == null) {
            return null;
        }
        return categoria.getCodigo();
    }

    @Override
    public CategoriaProduto convertToEntityAttribute(String codigo) {
        return CategoriaProduto.of(codigo);
    }
}
