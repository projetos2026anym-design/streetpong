package com.street.pong.config.exception;

import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ProblemTypeTest {

    @Test
    public void values() {
        assertThat(ProblemType.values()).hasSize(10);
    }

    @Test
    public void titles() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(ProblemType.DADOS_INVALIDOS.getTitle()).isEqualTo("Dados inválidos");
            s.assertThat(ProblemType.VIOLACAO_REGRA_NEGOCIO.getTitle()).isEqualTo("Violação de regra de negócio");
            s.assertThat(ProblemType.RECURSO_NAO_ENCONTRADO.getTitle()).isEqualTo("Recurso não encontrado");
            s.assertThat(ProblemType.ACESSO_NEGADO.getTitle()).isEqualTo("Acesso negado");
            s.assertThat(ProblemType.FALHA_COMUNICACAO.getTitle()).isEqualTo("Falha de comunicação");
            s.assertThat(ProblemType.RECURSO_EM_USO.getTitle()).isEqualTo("Recurso em uso");
            s.assertThat(ProblemType.PARAMETRO_INVALIDO.getTitle()).isEqualTo("Parâmetro inválido");
            s.assertThat(ProblemType.ERRO_INESPERADO.getTitle()).isEqualTo("Erro inesperado");
            s.assertThat(ProblemType.ERRO_DE_SISTEMA.getTitle()).isEqualTo("Erro de sistema");
            s.assertThat(ProblemType.CONFLITO.getTitle()).isEqualTo("Conflito");
        });
    }
}
