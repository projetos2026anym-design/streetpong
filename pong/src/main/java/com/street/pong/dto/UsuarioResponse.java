package com.street.pong.dto;

import com.street.pong.model.Usuario;

import java.util.UUID;

public record UsuarioResponse(UUID uuid,
                              String nome,
                              String email) {

    public static UsuarioResponse of(Usuario usuario) {
        return new UsuarioResponse(usuario.getUuid(), usuario.getNome(), usuario.getEmail());
    }
}
