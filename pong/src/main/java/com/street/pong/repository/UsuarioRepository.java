package com.street.pong.repository;

import com.street.pong.enums.TipoUsuario;
import com.street.pong.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Usuario findByEmail(String email);

    Usuario findByCpf(String cpf);

    List<Usuario> findByTipoUsuario(TipoUsuario tipoUsuario);
}
