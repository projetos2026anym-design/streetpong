package com.street.pong.service;

import com.street.pong.enums.SimNao;
import com.street.pong.exception.PreCondicaoFalhouException;
import com.street.pong.model.Aula;
import com.street.pong.model.HistoricoAula;
import com.street.pong.model.Usuario;
import com.street.pong.repository.HistoricoAulaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class HistoricoAulaService extends SuperService<HistoricoAula, UUID, HistoricoAulaRepository> {

    public HistoricoAulaService(HistoricoAulaRepository repository) {
        super(repository);
    }

    public HistoricoAula inscrever(Aula aula, Usuario aluno) {
        if (repository.existsByAulaAndAluno(aula, aluno)) {
            throw new PreCondicaoFalhouException("Aluno já inscrito nesta aula");
        }
        if (repository.findByAula(aula).size() >= aula.getCapacidade()) {
            throw new PreCondicaoFalhouException("Aula já atingiu a capacidade máxima");
        }
        return save(new HistoricoAula(aula, aluno));
    }

    public void removerAluno(Aula aula, Usuario aluno) {
        HistoricoAula historico = repository.findByAulaAndAluno(aula, aluno)
                .orElseThrow(() -> new PreCondicaoFalhouException("Aluno não está inscrito nesta aula"));
        repository.delete(historico);
    }

    public HistoricoAula confirmarPresenca(UUID uuid) {
        HistoricoAula historico = findById(uuid);
        historico.confirmarPresenca();
        return save(historico);
    }

    public HistoricoAula registrarFalta(UUID uuid) {
        HistoricoAula historico = findById(uuid);
        historico.registrarFalta();
        return save(historico);
    }

    public List<HistoricoAula> listarPorAula(Aula aula) {
        return repository.findByAula(aula);
    }

    public List<HistoricoAula> listarPorAluno(Usuario aluno) {
        return repository.findByAluno(aluno);
    }

    public List<HistoricoAula> listarPresentes(Aula aula) {
        return repository.findByAulaAndPresente(aula, SimNao.SIM);
    }

    public List<HistoricoAula> listarFaltosos(Aula aula) {
        return repository.findByAulaAndPresente(aula, SimNao.NAO);
    }
}
