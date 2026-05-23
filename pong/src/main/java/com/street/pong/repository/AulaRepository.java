package com.street.pong.repository;

import com.street.pong.enums.Status;
import com.street.pong.model.Aula;
import com.street.pong.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AulaRepository extends JpaRepository<Aula, UUID> {

    List<Aula> findByProfessor(Usuario professor);

    List<Aula> findByStatus(Status status);

    List<Aula> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim);

    List<Aula> findByProfessorAndDataHoraBetween(Usuario professor, LocalDateTime inicio, LocalDateTime fim);
}
