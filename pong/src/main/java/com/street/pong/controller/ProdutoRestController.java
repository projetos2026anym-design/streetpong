package com.street.pong.controller;

import com.street.pong.config.security.Alianca;
import com.street.pong.dto.produto.ProdutoResponse;
import com.street.pong.enums.TipoUsuario;
import com.street.pong.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Produtos", description = "Consulta de produtos do bar e materiais")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v0/produtos")
public class ProdutoRestController {

    private final ProdutoService produtoService;

    @Operation(summary = "Lista todos os produtos ativos")
    @Alianca({TipoUsuario.ADMIN, TipoUsuario.PROFESSOR, TipoUsuario.ALUNO, TipoUsuario.FUNCIONARIO})
    @GetMapping
    public ResponseEntity<List<ProdutoResponse>> listarAtivos() {
        List<ProdutoResponse> produtos = produtoService.listarAtivos()
                .stream()
                .map(ProdutoResponse::of)
                .toList();
        return ResponseEntity.ok(produtos);
    }
}
