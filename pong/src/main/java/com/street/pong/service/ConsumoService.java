package com.street.pong.service;

import com.street.pong.enums.StatusConsumo;
import com.street.pong.model.Consumo;
import com.street.pong.model.Produto;
import com.street.pong.model.Usuario;
import com.street.pong.repository.ConsumoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ConsumoService extends SuperService<Consumo, UUID, ConsumoRepository> {

    private final ProdutoService produtoService;

    public ConsumoService(ConsumoRepository repository, ProdutoService produtoService) {
        super(repository);
        this.produtoService = produtoService;
    }

    public Consumo registrar(Usuario usuario, Produto produto, int quantidade) {
        produtoService.removerEstoque(produto.getUuid(), quantidade);
        return save(new Consumo(usuario, produto, quantidade));
    }

    public Consumo registrarPagamento(UUID uuid) {
        Consumo consumo = findById(uuid);
        consumo.registrarPagamento();
        return save(consumo);
    }

    public Consumo cancelar(UUID uuid) {
        Consumo consumo = findById(uuid);
        consumo.cancelar();
        produtoService.adicionarEstoque(consumo.getProduto().getUuid(), consumo.getQuantidade());
        return save(consumo);
    }

    public List<Consumo> listarPorUsuario(Usuario usuario) {
        return repository.findByUsuario(usuario);
    }

    public List<Consumo> listarPendentesPorUsuario(Usuario usuario) {
        return repository.findByUsuarioAndStatus(usuario, StatusConsumo.PENDENTE);
    }

    public List<Consumo> listarPendentes() {
        return repository.findByStatus(StatusConsumo.PENDENTE);
    }
}
