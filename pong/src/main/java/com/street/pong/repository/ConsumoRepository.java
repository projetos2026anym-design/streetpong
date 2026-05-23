package com.street.pong.repository;

import com.street.pong.enums.StatusConsumo;
import com.street.pong.model.Consumo;
import com.street.pong.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ConsumoRepository extends JpaRepository<Consumo, UUID> {

    List<Consumo> findByUsuario(Usuario usuario);

    List<Consumo> findByUsuarioAndStatus(Usuario usuario, StatusConsumo status);

    List<Consumo> findByStatus(StatusConsumo status);

    List<Consumo> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim);

    List<Consumo> findByUsuarioAndDataHoraBetween(Usuario usuario, LocalDateTime inicio, LocalDateTime fim);
}
