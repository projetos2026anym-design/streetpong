package com.street.pong.config.exception;

import org.assertj.core.api.SoftAssertions;
import org.springframework.http.HttpStatus;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ProblemTest {

    @Test
    public void createBuilder() {
        Problem problem = Problem.createBuilder(
                HttpStatus.BAD_REQUEST, ProblemType.DADOS_INVALIDOS, "detalhe",
                ExceptionCode.ARGUMENTO_INVALIDO, ExceptionType.ERROR, "ctx-token", "mensagem");

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(problem.getStatusCode()).isEqualTo(400);
            s.assertThat(problem.getTitle()).isEqualTo("Dados inválidos");
            s.assertThat(problem.getDetail()).isEqualTo("detalhe");
            s.assertThat(problem.getUserMessage()).isEqualTo("mensagem");
            s.assertThat(problem.getCode()).isEqualTo(ExceptionCode.ARGUMENTO_INVALIDO);
            s.assertThat(problem.getExceptionType()).isEqualTo(ExceptionType.ERROR);
            s.assertThat(problem.getContextToken()).isEqualTo("ctx-token");
            s.assertThat(problem.getObjects()).isNull();
        });
    }

    @Test
    public void createProblemViolacaoRegraNegocio() {
        Problem problem = Problem.createProblemViolacaoRegraNegocio(new RuntimeException("violação"));

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(problem.getStatusCode()).isEqualTo(412);
            s.assertThat(problem.getTitle()).isEqualTo("Violação de regra de negócio");
            s.assertThat(problem.getDetail()).isEqualTo("violação");
        });
    }

    @Test
    public void createProblemRecursoNaoEncontradoComException() {
        Problem problem = Problem.createProblemRecursoNaoEncontrado(new RuntimeException("não encontrado"));

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(problem.getStatusCode()).isEqualTo(404);
            s.assertThat(problem.getTitle()).isEqualTo("Recurso não encontrado");
            s.assertThat(problem.getDetail()).isEqualTo("não encontrado");
        });
    }

    @Test
    public void createProblemRecursoNaoEncontradoComDetail() {
        Problem problem = Problem.createProblemRecursoNaoEncontrado("Usuário não encontrado");

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(problem.getStatusCode()).isEqualTo(404);
            s.assertThat(problem.getDetail()).isEqualTo("Usuário não encontrado");
        });
    }

    @Test
    public void createProblemNenhumResultadoEncontrado() {
        Problem problem = Problem.createProblemNenhumResultadoEncontrado();

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(problem.getStatusCode()).isEqualTo(404);
            s.assertThat(problem.getDetail()).isEqualTo("Nenhum resultado encontrado");
            s.assertThat(problem.getCode()).isEqualTo(ExceptionCode.RESULTADO_NAO_ENCONTRADO);
        });
    }

    @Test
    public void createProblemRecursoEmUso() {
        Problem problem = Problem.createProblemRecursoEmUso();

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(problem.getStatusCode()).isEqualTo(409);
            s.assertThat(problem.getTitle()).isEqualTo("Recurso em uso");
            s.assertThat(problem.getCode()).isEqualTo(ExceptionCode.RECURSO_EM_USO);
        });
    }

    @Test
    public void createProblemMsgGenerica() {
        Problem problem = Problem.createProblemMsgGenerica(
                HttpStatus.UNAUTHORIZED, ProblemType.ACESSO_NEGADO, "sem token",
                ExceptionType.ERROR, "ctx");

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(problem.getStatusCode()).isEqualTo(401);
            s.assertThat(problem.getTitle()).isEqualTo("Acesso negado");
            s.assertThat(problem.getDetail()).isEqualTo("sem token");
            s.assertThat(problem.getContextToken()).isEqualTo("ctx");
        });
    }

    @Test
    public void createProblemSemTokenException() {
        Problem problem = Problem.createProblemSemTokenException();

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(problem.getStatusCode()).isEqualTo(401);
            s.assertThat(problem.getDetail()).isEqualTo("Acesso não autorizado");
            s.assertThat(problem.getCode()).isEqualTo(ExceptionCode.ACESSO_NEGADO);
        });
    }

    @Test
    public void getStatus() {
        Problem problem = Problem.createProblemRecursoNaoEncontrado("detalhe");
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
