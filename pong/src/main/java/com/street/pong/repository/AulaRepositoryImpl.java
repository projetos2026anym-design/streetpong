package com.street.pong.repository;

import com.street.pong.enums.Status;
import com.street.pong.model.Aula;
import com.street.pong.model.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.util.List;

public class AulaRepositoryImpl implements AulaRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Aula> findByStatus(Status status) {
        return em.createQuery(
                        """
                                SELECT a
                                FROM Aula a
                                LEFT JOIN FETCH a.professor
                                WHERE a.status = :status
                                """,
                        Aula.class)
                .setParameter("status", status)
                .getResultList();
    }

    @Override
    public List<Aula> findByProfessor(Usuario professor) {
        return em.createQuery(
                        "SELECT a FROM Aula a LEFT JOIN FETCH a.professor WHERE a.professor = :professor",
                        Aula.class)
                .setParameter("professor", professor)
                .getResultList();
    }

    @Override
    public List<Aula> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim) {
        return em.createQuery(
                        "SELECT a FROM Aula a LEFT JOIN FETCH a.professor WHERE a.dataHora BETWEEN :inicio AND :fim",
                        Aula.class)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim)
                .getResultList();
    }
}
