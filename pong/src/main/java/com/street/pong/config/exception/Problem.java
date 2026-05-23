package com.street.pong.config.exception;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

@JsonInclude(Include.NON_NULL)
@Getter
public class Problem {

    static final String MSG_ERRO_GENERICA_USUARIO_FINAL =
            "Ocorreu um erro inesperado no sistema. Tente novamente e se o problema persistir, entre em contato com o suporte.";

    private final Integer statusCode;
    private final OffsetDateTime timestamp;
    private final String title;
    private final String detail;
    private final String userMessage;
    private final List<Object> objects;
    private final ExceptionCode code;
    private final ExceptionType exceptionType;
    private final String contextToken;

    protected Problem(Integer statusCode, OffsetDateTime timestamp, String title, String detail,
                      String userMessage, List<Object> objects, ExceptionCode code,
                      ExceptionType exceptionType, String contextToken) {
        this.statusCode = statusCode;
        this.timestamp = timestamp;
        this.title = title;
        this.detail = detail;
        this.userMessage = userMessage;
        this.objects = objects;
        this.code = code;
        this.exceptionType = exceptionType;
        this.contextToken = contextToken;
    }

    public static Problem createBuilder(HttpStatusCode status, ProblemType problemType,
                                        String detail, ExceptionCode code,
                                        ExceptionType exceptionType, String contextToken,
                                        String userMessage) {
        return new Problem(status.value(), OffsetDateTime.now(), problemType.getTitle(),
                detail, userMessage, null, code, exceptionType, contextToken);
    }

    public static Problem createBuilder(HttpStatusCode status, ProblemType problemType,
                                        String detail, ExceptionCode code,
                                        ExceptionType exceptionType, String contextToken,
                                        String userMessage, List<Object> objects) {
        return new Problem(status.value(), OffsetDateTime.now(), problemType.getTitle(),
                detail, userMessage, objects, code, exceptionType, contextToken);
    }

    public static Problem createProblemViolacaoRegraNegocio(Exception ex) {
        return createProblem(ex, HttpStatus.PRECONDITION_FAILED, ProblemType.VIOLACAO_REGRA_NEGOCIO, ExceptionCode.VIOLACAO_REGRA_NEGOCIO);
    }

    public static Problem createProblemRecursoNaoEncontrado(Exception ex) {
        return createProblem(ex, HttpStatus.NOT_FOUND, ProblemType.RECURSO_NAO_ENCONTRADO, ExceptionCode.RECURSO_NAO_ENCONTRADO);
    }

    public static Problem createProblemRecursoNaoEncontrado(String detail) {
        return createBuilder(HttpStatus.NOT_FOUND, ProblemType.RECURSO_NAO_ENCONTRADO, detail, ExceptionCode.RECURSO_NAO_ENCONTRADO,
                ExceptionType.ERROR, null, detail);
    }

    public static Problem createProblemNenhumResultadoEncontrado() {
        String detail = "Nenhum resultado encontrado";
        return createBuilder(HttpStatus.NOT_FOUND, ProblemType.RECURSO_NAO_ENCONTRADO, detail, ExceptionCode.RESULTADO_NAO_ENCONTRADO,
                ExceptionType.ERROR, null, detail);
    }

    public static Problem createProblemRecursoEmUso() {
        ProblemType problemType = ProblemType.RECURSO_EM_USO;
        return createBuilder(HttpStatus.CONFLICT, problemType, problemType.getTitle(), ExceptionCode.RECURSO_EM_USO, ExceptionType.ERROR, null,
                problemType.getTitle());
    }

    public static Problem createProblemMsgGenerica(HttpStatusCode status, ProblemType problemType, String detail, ExceptionType exceptionType, String contextToken) {
        return createBuilder(status, problemType, detail, ExceptionCode.ERRO_GENERICO, exceptionType, contextToken, detail);
    }

    private static Problem createProblem(Exception ex, HttpStatus status, ProblemType problemType, ExceptionCode code) {
        String detail = ex.getMessage();
        return createBuilder(status, problemType, detail, code, ExceptionType.ERROR, null, detail);
    }

    public static Problem createProblemSemTokenException() {
        String detail = "Acesso não autorizado";
        return createBuilder(HttpStatus.UNAUTHORIZED, ProblemType.ACESSO_NEGADO, detail, ExceptionCode.ACESSO_NEGADO, ExceptionType.ERROR, null,
                detail);
    }

    @JsonIgnore
    public HttpStatus getStatus() {
        return HttpStatus.valueOf(statusCode);
    }

    @Getter
    @AllArgsConstructor
    public static class Object implements Comparable<Object> {
        private String name;
        private String userMessage;

        @Override
        public int compareTo(Object o) {
            Comparator<String> cmp = Comparator.nullsFirst(Comparator.naturalOrder());
            int c = cmp.compare(name, o.name);
            return c != 0 ? c : cmp.compare(userMessage, o.userMessage);
        }
    }
}
