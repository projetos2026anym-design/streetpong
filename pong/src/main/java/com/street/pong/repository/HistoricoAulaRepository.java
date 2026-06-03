package com.street.pong.repository;

import com.street.pong.enums.SimNao;
import com.street.pong.model.Aula;
import com.street.pong.model.HistoricoAula;
import com.street.pong.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HistoricoAulaRepository extends JpaRepository<HistoricoAula, UUID> {

    List<HistoricoAula> findByAula(Aula aula);

    List<HistoricoAula> findByAluno(Usuario aluno);

    List<HistoricoAula> findByAulaAndPresente(Aula aula, SimNao simNao);

    Optional<HistoricoAula> findByAulaAndAluno(Aula aula, Usuario aluno);

    boolean existsByAulaAndAluno(Aula aula, Usuario aluno);
}
