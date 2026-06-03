package com.street.pong.service;

import com.street.pong.AbstractIntegrationIT;
import com.street.pong.dto.produto.ProdutoCadastroRequest;
import com.street.pong.enums.CategoriaProduto;
import com.street.pong.enums.StatusConsumo;
import com.street.pong.exception.PreCondicaoFalhouException;
import com.street.pong.model.Consumo;
import com.street.pong.model.Produto;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import org.assertj.core.api.SoftAssertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class ConsumoServiceIT extends AbstractIntegrationIT {

    @Autowired
    private ConsumoService consumoService;

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private Usuario usuario() {
        return usuarioRepository.findByEmail("andrefranco001@gmail.com");
    }

    private Produto novoProduto() {
        return produtoService.cadastrar(new ProdutoCadastroRequest(
                "Bebida Teste", new BigDecimal("8.00"), 20, CategoriaProduto.BEBIDA, null));
    }

    @Test
    public void registrar() {
        Produto produto = novoProduto();
        Consumo consumo = consumoService.registrar(usuario(), produto, 3);

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(consumo.getUuid()).isNotNull();
            s.assertThat(consumo.getQuantidade()).isEqualTo(3);
            s.assertThat(consumo.getValorUnitario()).isEqualByComparingTo("8.00");
            s.assertThat(consumo.getValorTotal()).isEqualByComparingTo("24.00");
            s.assertThat(consumo.getStatus()).isEqualTo(StatusConsumo.PENDENTE);
        });
    }

    @Test
    public void registrarDecrementaEstoque() {
        Produto produto = novoProduto();
        consumoService.registrar(usuario(), produto, 5);

        assertThat(produtoService.findById(produto.getUuid()).getEstoque()).isEqualTo(15);
    }

    @Test
    public void registrarPagamento() {
        Consumo consumo = consumoService.registrar(usuario(), novoProduto(), 1);
        Consumo pago = consumoService.registrarPagamento(consumo.getUuid());

        assertThat(pago.getStatus()).isEqualTo(StatusConsumo.PAGO);
    }

    @Test
    public void cancelar() {
        Produto produto = novoProduto();
        Consumo consumo = consumoService.registrar(usuario(), produto, 3);
        consumoService.cancelar(consumo.getUuid());

        assertThat(produtoService.findById(produto.getUuid()).getEstoque()).isEqualTo(20);
    }

    @Test(expectedExceptions = PreCondicaoFalhouException.class,
            expectedExceptionsMessageRegExp = "Consumo já pago não pode ser cancelado")
    public void cancelarConsumoPago() {
        Consumo consumo = consumoService.registrar(usuario(), novoProduto(), 1);
        consumoService.registrarPagamento(consumo.getUuid());
        consumoService.cancelar(consumo.getUuid());
    }

    @Test
    public void listarPorUsuario() {
        Consumo consumo = consumoService.registrar(usuario(), novoProduto(), 1);
        assertThat(consumoService.listarPorUsuario(usuario()))
                .anyMatch(c -> c.getUuid().equals(consumo.getUuid()));
    }

    @Test
    public void listarPendentesPorUsuario() {
        Consumo consumo = consumoService.registrar(usuario(), novoProduto(), 1);
        assertThat(consumoService.listarPendentesPorUsuario(usuario()))
                .anyMatch(c -> c.getUuid().equals(consumo.getUuid()));
    }

    @Test
    public void listarPendentesPorUsuarioNaoRetornaPago() {
        Consumo consumo = consumoService.registrar(usuario(), novoProduto(), 1);
        consumoService.registrarPagamento(consumo.getUuid());
        assertThat(consumoService.listarPendentesPorUsuario(usuario()))
                .noneMatch(c -> c.getUuid().equals(consumo.getUuid()));
    }

    @Test
    public void listarPendentes() {
        Consumo consumo = consumoService.registrar(usuario(), novoProduto(), 1);
        assertThat(consumoService.listarPendentes())
                .anyMatch(c -> c.getUuid().equals(consumo.getUuid()));
    }
}
