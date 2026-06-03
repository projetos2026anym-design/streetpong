package com.street.pong.service;

import com.street.pong.enums.Status;
import com.street.pong.exception.PreCondicaoFalhouException;
import com.street.pong.model.Aula;
import com.street.pong.model.Usuario;
import com.street.pong.repository.AulaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AulaService extends SuperService<Aula, UUID, AulaRepository> {

    public AulaService(AulaRepository repository) {
        super(repository);
    }

    public Aula agendar(Usuario professor, LocalDateTime dataHora, int duracaoMinutos, int capacidade) {
        return save(new Aula(professor, dataHora, duracaoMinutos, capacidade));
    }

    public Aula reagendar(UUID uuid, LocalDateTime novaData) {
        Aula aula = findById(uuid);
        aula.reagendar(novaData);
        return save(aula);
    }

    public Aula cancelar(UUID uuid) {
        Aula aula = findById(uuid);
        aula.cancelar();
        return save(aula);
    }

    public Aula atribuirProfessor(UUID uuid, Usuario usuario) {
        if (!usuario.getTipoUsuario().isProfessor()) {
            throw new PreCondicaoFalhouException("Usuário informado não é professor.");
        }
        Aula aula = findById(uuid);
        aula.atribuirProfessor(usuario);
        return save(aula);
    }

    public List<Aula> listarAtivas() {
        return repository.findByStatus(Status.ATIVO);
    }

    public List<Aula> listarPorProfessor(Usuario professor) {
        return repository.findByProfessor(professor);
    }

    public List<Aula> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return repository.findByDataHoraBetween(inicio, fim);
    }
}
