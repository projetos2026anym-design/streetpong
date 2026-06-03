package com.street.pong.service;

import com.street.pong.dto.produto.AtualizarPrecoRequest;
import com.street.pong.dto.produto.ProdutoCadastroRequest;
import com.street.pong.enums.CategoriaProduto;
import com.street.pong.enums.Status;
import com.street.pong.model.Produto;
import com.street.pong.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ProdutoService extends SuperService<Produto, UUID, ProdutoRepository> {

    public ProdutoService(ProdutoRepository repository) {
        super(repository);
    }

    public Produto cadastrar(ProdutoCadastroRequest request) {
        return save(Produto.of(request));
    }

    public Produto atualizarPreco(UUID uuid, AtualizarPrecoRequest request) {
        Produto produto = findById(uuid);
        produto.atualizarPreco(request.preco());
        return save(produto);
    }

    public Produto adicionarEstoque(UUID uuid, int quantidade) {
        Produto produto = findById(uuid);
        produto.adicionarEstoque(quantidade);
        return save(produto);
    }

    public Produto removerEstoque(UUID uuid, int quantidade) {
        Produto produto = findById(uuid);
        produto.removerEstoque(quantidade);
        return save(produto);
    }

    public Produto inativar(UUID uuid) {
        Produto produto = findById(uuid);
        produto.inativar();
        return save(produto);
    }

    public List<Produto> listarAtivos() {
        return repository.findByStatus(Status.ATIVO);
    }

    public List<Produto> listarPorCategoria(CategoriaProduto categoria) {
        return repository.findByCategoriaAndStatus(categoria, Status.ATIVO);
    }

    public List<Produto> listarComEstoque() {
        return repository.findByEstoqueGreaterThan(0);
    }
}
