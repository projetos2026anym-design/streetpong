package com.street.pong.service;

import com.street.pong.AbstractIntegrationIT;
import com.street.pong.enums.StatusMensalidade;
import com.street.pong.exception.PreCondicaoFalhouException;
import com.street.pong.model.Mensalidade;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import org.assertj.core.api.SoftAssertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

public class MensalidadeServiceIT extends AbstractIntegrationIT {

    @Autowired
    private MensalidadeService mensalidadeService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private Usuario usuario() {
        return usuarioRepository.findByEmail("nicolastamashiro@streetpongcom");
    }

    private Mensalidade novaMensalidade() {
        return mensalidadeService.registrar(usuario(), new BigDecimal("120.00"),
                6, 2099, LocalDate.of(2099, 6, 10));
    }

    @Test
    public void registrar() {
        Mensalidade m = novaMensalidade();

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(m.getUuid()).isNotNull();
            s.assertThat(m.getValor()).isEqualByComparingTo("120.00");
            s.assertThat(m.getMesReferencia()).isEqualTo(6);
            s.assertThat(m.getAnoReferencia()).isEqualTo(2099);
            s.assertThat(m.getStatus()).isEqualTo(StatusMensalidade.PENDENTE);
        });
    }

    @Test(expectedExceptions = PreCondicaoFalhouException.class,
            expectedExceptionsMessageRegExp = "Mensalidade já registrada para este mês/ano")
    public void registrarDuplicada() {
        novaMensalidade();
        novaMensalidade();
    }

    @Test
    public void registrarPagamento() {
        Mensalidade m = novaMensalidade();
        Mensalidade paga = mensalidadeService.registrarPagamento(m.getUuid(), LocalDate.now());

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(paga.getStatus()).isEqualTo(StatusMensalidade.PAGO);
            s.assertThat(paga.getDataPagamento()).isEqualTo(LocalDate.now());
        });
    }

    @Test
    public void marcarAtrasado() {
        Mensalidade m = novaMensalidade();
        Mensalidade atrasada = mensalidadeService.marcarAtrasado(m.getUuid());

        assertThat(atrasada.getStatus()).isEqualTo(StatusMensalidade.ATRASADO);
    }

    @Test(expectedExceptions = PreCondicaoFalhouException.class,
            expectedExceptionsMessageRegExp = "Somente mensalidades pendentes podem ser marcadas como atrasadas")
    public void marcarAtrasadoNaoPendente() {
        Mensalidade m = novaMensalidade();
        mensalidadeService.registrarPagamento(m.getUuid(), LocalDate.now());
        mensalidadeService.marcarAtrasado(m.getUuid());
    }

    @Test
    public void listarPorUsuario() {
        Mensalidade m = novaMensalidade();
        assertThat(mensalidadeService.listarPorUsuario(usuario()))
                .anyMatch(men -> men.getUuid().equals(m.getUuid()));
    }

    @Test
    public void listarPendentes() {
        Mensalidade m = novaMensalidade();
        assertThat(mensalidadeService.listarPendentes())
                .anyMatch(men -> men.getUuid().equals(m.getUuid()));
    }

    @Test
    public void listarAtrasadas() {
        Mensalidade m = novaMensalidade();
        mensalidadeService.marcarAtrasado(m.getUuid());
        assertThat(mensalidadeService.listarAtrasadas())
                .anyMatch(men -> men.getUuid().equals(m.getUuid()));
    }

    @Test
    public void listarPorMes() {
        Mensalidade m = novaMensalidade();
        assertThat(mensalidadeService.listarPorMes(6, 2099))
                .anyMatch(men -> men.getUuid().equals(m.getUuid()));
    }
}
