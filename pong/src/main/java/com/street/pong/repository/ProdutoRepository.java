package com.street.pong.repository;

import com.street.pong.enums.CategoriaProduto;
import com.street.pong.enums.Status;
import com.street.pong.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, UUID> {

    List<Produto> findByStatus(Status status);

    List<Produto> findByCategoria(CategoriaProduto categoria);

    List<Produto> findByCategoriaAndStatus(CategoriaProduto categoria, Status status);

    List<Produto> findByEstoqueGreaterThan(int quantidade);
}
