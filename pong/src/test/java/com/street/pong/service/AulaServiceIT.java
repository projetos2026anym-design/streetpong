package com.street.pong.service;

import com.street.pong.AbstractIntegrationIT;
import com.street.pong.enums.Status;
import com.street.pong.model.Aula;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import org.assertj.core.api.SoftAssertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class AulaServiceIT extends AbstractIntegrationIT {

    @Autowired
    private AulaService aulaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private Usuario professor() {
        return usuarioRepository.findByEmail("gabrielyuzo@streetpongcom");
    }

    private Aula novaAula() {
        return aulaService.agendar(professor(), LocalDateTime.now().plusDays(1), 60, 10);
    }

    @Test
    public void agendar() {
        Aula aula = novaAula();

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(aula.getUuid()).isNotNull();
            s.assertThat(aula.getDuracaoMinutos()).isEqualTo(60);
            s.assertThat(aula.getCapacidade()).isEqualTo(10);
            s.assertThat(aula.getStatus()).isEqualTo(Status.ATIVO);
            s.assertThat(aula.getProfessor().getUuid()).isEqualTo(professor().getUuid());
        });
    }

    @Test
    public void reagendar() {
        Aula aula = novaAula();
        LocalDateTime novaData = LocalDateTime.now().plusDays(5);

        Aula reagendada = aulaService.reagendar(aula.getUuid(), novaData);

        assertThat(reagendada.getDataHora()).isEqualTo(novaData);
    }

    @Test
    public void cancelar() {
        Aula aula = novaAula();
        Aula cancelada = aulaService.cancelar(aula.getUuid());

        assertThat(cancelada.getStatus()).isEqualTo(Status.INATIVO);
    }

    @Test
    public void listarAtivas() {
        Aula aula = novaAula();
        assertThat(aulaService.listarAtivas())
                .anyMatch(a -> a.getUuid().equals(aula.getUuid()));
    }

    @Test
    public void listarAtivasNaoRetornaCancelada() {
        Aula aula = novaAula();
        aulaService.cancelar(aula.getUuid());
        assertThat(aulaService.listarAtivas())
                .noneMatch(a -> a.getUuid().equals(aula.getUuid()));
    }

    @Test
    public void listarPorProfessor() {
        Aula aula = novaAula();
        assertThat(aulaService.listarPorProfessor(professor()))
                .anyMatch(a -> a.getUuid().equals(aula.getUuid()));
    }

    @Test
    public void listarPorPeriodo() {
        LocalDateTime dataHora = LocalDateTime.now().plusDays(3);
        Aula aula = aulaService.agendar(professor(), dataHora, 45, 8);

        assertThat(aulaService.listarPorPeriodo(
                LocalDateTime.now().plusDays(2),
                LocalDateTime.now().plusDays(4)))
                .anyMatch(a -> a.getUuid().equals(aula.getUuid()));
    }

    @Test
    public void listarPorPeriodoForaDoIntervalo() {
        Aula aula = aulaService.agendar(professor(), LocalDateTime.now().plusDays(10), 45, 8);

        assertThat(aulaService.listarPorPeriodo(
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(5)))
                .noneMatch(a -> a.getUuid().equals(aula.getUuid()));
    }

    @Test
    public void atribuirProfessor() {
        Aula aula = novaAula();
        aula.atribuirProfessor(professor());
    }
}
