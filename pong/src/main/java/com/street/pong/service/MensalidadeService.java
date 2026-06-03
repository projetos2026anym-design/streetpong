package com.street.pong.service;

import com.street.pong.exception.PreCondicaoFalhouException;
import com.street.pong.enums.StatusMensalidade;
import com.street.pong.model.Mensalidade;
import com.street.pong.model.Usuario;
import com.street.pong.repository.MensalidadeRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class MensalidadeService extends SuperService<Mensalidade, UUID, MensalidadeRepository> {

    public MensalidadeService(MensalidadeRepository repository) {
        super(repository);
    }

    public Mensalidade registrar(Usuario usuario, BigDecimal valor, int mes, int ano, LocalDate dataVencimento) {
        if (repository.existsByUsuarioAndMesReferenciaAndAnoReferencia(usuario, mes, ano)) {
            throw new PreCondicaoFalhouException("Mensalidade já registrada para este mês/ano");
        }
        return save(new Mensalidade(usuario, valor, mes, ano, dataVencimento));
    }

    public Mensalidade registrarPagamento(UUID uuid, LocalDate dataPagamento) {
        Mensalidade mensalidade = findById(uuid);
        mensalidade.registrarPagamento(dataPagamento);
        return save(mensalidade);
    }

    public Mensalidade marcarAtrasado(UUID uuid) {
        Mensalidade mensalidade = findById(uuid);
        mensalidade.marcarAtrasado();
        return save(mensalidade);
    }

    public List<Mensalidade> listarPorUsuario(Usuario usuario) {
        return repository.findByUsuario(usuario);
    }

    public List<Mensalidade> listarPendentes() {
        return repository.findByStatus(StatusMensalidade.PENDENTE);
    }

    public List<Mensalidade> listarAtrasadas() {
        return repository.findByStatus(StatusMensalidade.ATRASADO);
    }

    public List<Mensalidade> listarPorMes(int mes, int ano) {
        return repository.findByMesReferenciaAndAnoReferencia(mes, ano);
    }
}
