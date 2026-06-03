package com.street.pong.repository;

import com.street.pong.enums.Status;
import com.street.pong.model.Aula;
import com.street.pong.model.Usuario;

import java.time.LocalDateTime;
import java.util.List;

public interface AulaRepositoryCustom {

    List<Aula> findByStatus(Status status);

    List<Aula> findByProfessor(Usuario professor);

    List<Aula> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim);
}
