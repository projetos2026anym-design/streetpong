package com.street.pong.dto.usuario;

import com.street.pong.enums.TipoUsuario;
import com.street.pong.model.Usuario;

import java.nio.file.Path;
import java.util.UUID;

public record UsuarioResponse(
        UUID uuid,
        String nome,
        String email,
        String cpf,
        String telefone,
        String tipoUsuario,
        String fotoUrl
) {

    public static UsuarioResponse of(Usuario usuario, Path fotoPath) {
        String fotoUrl = (fotoPath != null && fotoPath.toFile().exists())
                ? "/api/v0/usuarios/" + usuario.getUuid() + "/foto"
                : null;
        return new UsuarioResponse(
                usuario.getUuid(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getCpf(),
                usuario.getTelefone(),
                usuario.getTipoUsuario().getCodigo(),
                fotoUrl
        );
    }
}
