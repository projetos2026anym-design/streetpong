package com.street.pong.service;

import com.street.pong.AbstractIntegrationIT;
import com.street.pong.exception.PreCondicaoFalhouException;
import com.street.pong.model.Aula;
import com.street.pong.model.HistoricoAula;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import org.assertj.core.api.SoftAssertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class HistoricoAulaServiceIT extends AbstractIntegrationIT {

    @Autowired
    private HistoricoAulaService historicoAulaService;

    @Autowired
    private AulaService aulaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private Aula novaAula() {
        Usuario professor = usuarioRepository.findByEmail("gabrielyuzo@streetpongcom");
        return aulaService.agendar(professor, LocalDateTime.now().plusDays(1), 60, 10);
    }

    private Usuario aluno() {
        return usuarioRepository.findByEmail("nicolastamashiro@streetpongcom");
    }

    @Test
    public void inscrever() {
        HistoricoAula historico = historicoAulaService.inscrever(novaAula(), aluno());

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(historico.getUuid()).isNotNull();
            s.assertThat(historico.getAluno().getUuid()).isEqualTo(aluno().getUuid());
            s.assertThat(historico.getPresente().toBoolean()).isFalse();
        });
    }

    @Test(expectedExceptions = PreCondicaoFalhouException.class,
            expectedExceptionsMessageRegExp = "Aluno já inscrito nesta aula")
    public void inscreverDuplicado() {
        Aula aula = novaAula();
        historicoAulaService.inscrever(aula, aluno());
        historicoAulaService.inscrever(aula, aluno());
    }

    @Test
    public void confirmarPresenca() {
        HistoricoAula historico = historicoAulaService.inscrever(novaAula(), aluno());
        HistoricoAula confirmado = historicoAulaService.confirmarPresenca(historico.getUuid());

        assertThat(confirmado.getPresente().toBoolean()).isTrue();
    }

    @Test
    public void registrarFalta() {
        HistoricoAula historico = historicoAulaService.inscrever(novaAula(), aluno());
        historicoAulaService.confirmarPresenca(historico.getUuid());
        HistoricoAula faltou = historicoAulaService.registrarFalta(historico.getUuid());

        assertThat(faltou.getPresente().toBoolean()).isFalse();
    }

    @Test
    public void listarPorAula() {
        Aula aula = novaAula();
        HistoricoAula historico = historicoAulaService.inscrever(aula, aluno());

        assertThat(historicoAulaService.listarPorAula(aula))
                .anyMatch(h -> h.getUuid().equals(historico.getUuid()));
    }

    @Test
    public void listarPorAluno() {
        HistoricoAula historico = historicoAulaService.inscrever(novaAula(), aluno());

        assertThat(historicoAulaService.listarPorAluno(aluno()))
                .anyMatch(h -> h.getUuid().equals(historico.getUuid()));
    }

    @Test
    public void listarPresentes() {
        Aula aula = novaAula();
        HistoricoAula historico = historicoAulaService.inscrever(aula, aluno());
        historicoAulaService.confirmarPresenca(historico.getUuid());

        assertThat(historicoAulaService.listarPresentes(aula))
                .anyMatch(h -> h.getUuid().equals(historico.getUuid()));
    }

    @Test
    public void listarFaltosos() {
        Aula aula = novaAula();
        HistoricoAula historico = historicoAulaService.inscrever(aula, aluno());

        assertThat(historicoAulaService.listarFaltosos(aula))
                .anyMatch(h -> h.getUuid().equals(historico.getUuid()));
    }
}
