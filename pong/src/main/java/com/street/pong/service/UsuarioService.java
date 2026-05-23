package com.street.pong.service;

import com.street.pong.config.exception.ExceptionType;
import com.street.pong.dto.UsuarioRequest;
import com.street.pong.dto.UsuarioResponse;
import com.street.pong.exception.PongException;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UsuarioService extends SuperService<Usuario, UUID, UsuarioRepository> {

    public UsuarioService(UsuarioRepository repository) {
        super(repository);
    }

    public UsuarioResponse createUser(UsuarioRequest request) {
        if (repository.findByEmail(request.email()) != null) {
            throw new PongException("", ExceptionType.ERROR, null);
        }
        if (repository.findByCpf(request.cpf()) != null) {
            throw new PongException("", ExceptionType.ERROR, null);
        }

        Usuario toSave = Usuario.of(request);
        Usuario usuario = save(toSave);
        return UsuarioResponse.of(usuario);
    }
}
