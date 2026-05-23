package com.street.pong.repository;

import com.street.pong.enums.StatusMensalidade;
import com.street.pong.model.Mensalidade;
import com.street.pong.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MensalidadeRepository extends JpaRepository<Mensalidade, UUID> {

    List<Mensalidade> findByUsuario(Usuario usuario);

    List<Mensalidade> findByUsuarioAndStatus(Usuario usuario, StatusMensalidade status);

    List<Mensalidade> findByMesReferenciaAndAnoReferencia(int mesReferencia, int anoReferencia);

    List<Mensalidade> findByStatus(StatusMensalidade status);

    boolean existsByUsuarioAndMesReferenciaAndAnoReferencia(Usuario usuario, int mesReferencia, int anoReferencia);
}
