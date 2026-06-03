package com.street.pong.config.exception;

import com.fasterxml.jackson.databind.JsonMappingException.Reference;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.PropertyBindingException;
import com.street.pong.exception.core.AcessoNegadoException;
import com.street.pong.exception.EntidadeNaoEncontradaException;
import com.street.pong.exception.PreCondicaoFalhouException;
import com.street.pong.exception.core.PongException;
import com.street.pong.exception.RegistroNaoEncontradoException;
import com.street.pong.exception.SemPermissaoException;
import com.street.pong.exception.SemRoleAliancaException;
import com.street.pong.exception.SemTokenException;
import com.street.pong.exception.UsuarioSemPermissaoException;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.jspecify.annotations.Nullable;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Order(2)
@ControllerAdvice(basePackages = "com.street.pong")
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private final MessageSource messageSource;

    public ApiExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    private static Throwable getRootCause(Throwable ex) {
        Throwable cause;
        Throwable root = ex;
        while ((cause = root.getCause()) != null) {
            root = cause;
        }
        return root;
    }

    private String joinPath(List<Reference> references) {
        return references.stream()
                .map(Reference::getFieldName)
                .collect(Collectors.joining("."));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        ProblemType problemType = ProblemType.DADOS_INVALIDOS;
        String detail = "Um ou mais campos estão inválidos. Faça o preenchimento correto e tente novamente.";
        BindingResult bindingResult = ex.getBindingResult();
        List<Problem.Object> problemObjects = bindingResult.getAllErrors().stream()
                .map(objectError -> {
                    String message = messageSource.getMessage(objectError, LocaleContextHolder.getLocale());
                    String name = objectError.getObjectName();
                    if (objectError instanceof FieldError fieldError) {
                        name = fieldError.getField();
                    }
                    return new Problem.Object(name, message);
                })
                .sorted()
                .toList();

        Problem problem = Problem.createBuilder(status, problemType, detail, ExceptionCode.ARGUMENTO_INVALIDO, ExceptionType.ERROR, null,
                detail, problemObjects);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleNoHandlerFoundException(NoHandlerFoundException ex, HttpHeaders headers,
                                                                   HttpStatusCode status, WebRequest request) {
        ProblemType problemType = ProblemType.RECURSO_NAO_ENCONTRADO;
        String detail = String.format("O recurso %s, que você tentou acessar, é inexistente.", ex.getRequestURL());
        Problem problem = Problem.createProblemMsgGenerica(status, problemType, detail, ExceptionType.ERROR, null);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers,
                                                        HttpStatusCode status, WebRequest request) {
        if (ex instanceof MethodArgumentTypeMismatchException methodArgumentTypeMismatchException) {
            return handleMethodArgumentTypeMismatch(methodArgumentTypeMismatchException, headers, status, request);
        }
        return super.handleTypeMismatch(ex, headers, status, request);
    }

    private ResponseEntity<Object> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex, HttpHeaders headers,
                                                                    HttpStatusCode status, WebRequest request) {
        ProblemType problemType = ProblemType.PARAMETRO_INVALIDO;
        String detail = String.format("O parâmetro de URL '%s' recebeu o valor '%s', que é de um tipo inválido. " +
                "Corrija e informe um valor compatível com o tipo %s.", ex.getName(), ex.getValue(), ex.getRequiredType().getSimpleName());
        Problem problem = Problem.createProblemMsgGenerica(status, problemType, detail, ExceptionType.ERROR, null);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    @Nullable
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {

        Throwable rootCause = getRootCause(ex);
        if (rootCause instanceof InvalidFormatException invalidFormatException) {
            return handleInvalidFormat(invalidFormatException, headers, status, request);
        } else if (rootCause instanceof PropertyBindingException propertyBindingException) {
            return handlePropertyBinding(propertyBindingException, headers, status, request);
        }

        ProblemType problemType = ProblemType.ERRO_INESPERADO;
        String detail = "O corpo da requisição está inválido. Verifique erro de sintaxe.";

        Problem problem = Problem.createProblemMsgGenerica(status, problemType, detail, ExceptionType.ERROR, null);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    private ResponseEntity<Object> handlePropertyBinding(PropertyBindingException ex, HttpHeaders headers, HttpStatusCode status,
                                                         WebRequest request) {
        String path = joinPath(ex.getPath());
        ProblemType problemType = ProblemType.ERRO_INESPERADO;
        String detail = String.format("A propriedade '%s' não existe. " + "Corrija ou remova essa propriedade e tente novamente.", path);
        Problem problem = Problem.createProblemMsgGenerica(status, problemType, detail, ExceptionType.ERROR, null);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    private ResponseEntity<Object> handleInvalidFormat(InvalidFormatException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String path = joinPath(ex.getPath());
        ProblemType problemType = ProblemType.ERRO_INESPERADO;
        String detail = String.format("A propriedade '%s' recebeu o valor '%s', " + "que é de um tipo inválido. " +
                "Corrija e informe um valor compatível com o tipo %s.", path, ex.getValue(), ex.getTargetType().getSimpleName());
        Problem problem = Problem.createProblemMsgGenerica(status, problemType, detail, ExceptionType.ERROR, null);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode status, WebRequest request) {
        if (body == null) {
            body = new Problem(status.value(), OffsetDateTime.now(), status.toString(), null,
                    Problem.MSG_ERRO_GENERICA_USUARIO_FINAL, null, null, null, ex.getMessage());
        } else if (body instanceof String string) {
            body = new Problem(status.value(), OffsetDateTime.now(), string, null,
                    Problem.MSG_ERRO_GENERICA_USUARIO_FINAL, null, null, null, null);
        }
        return super.handleExceptionInternal(ex, body, headers, status, request);
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<?> handleJwtException(JwtException ex, WebRequest request) {
        Problem problem = Problem.createProblemMsgGenerica(HttpStatus.UNAUTHORIZED, ProblemType.ACESSO_NEGADO,
                ex.getMessage(), ExceptionType.ERROR, null);
        return handleExceptionInternal(ex, problem, new HttpHeaders(), HttpStatus.UNAUTHORIZED, request);
    }

    @ExceptionHandler(SemTokenException.class)
    public ResponseEntity<?> handleSemTokenException(SemTokenException ex, WebRequest request) {
        Problem problem = Problem.createProblemMsgGenerica(HttpStatus.UNAUTHORIZED, ProblemType.ACESSO_NEGADO, ex.getMessage(),
                ex.getExceptionType(), ex.getContextToken());
        return handleExceptionInternal(ex, problem, new HttpHeaders(), problem.getStatus(), request);
    }

    @ExceptionHandler(UsuarioSemPermissaoException.class)
    public ResponseEntity<?> handleUsuarioSemPermissao(UsuarioSemPermissaoException ex, WebRequest request) {
        Problem problem = Problem.createProblemMsgGenerica(HttpStatus.UNAUTHORIZED, ProblemType.ACESSO_NEGADO, ex.getMessage(),
                ex.getExceptionType(), ex.getContextToken());
        return handleExceptionInternal(ex, problem, new HttpHeaders(), problem.getStatus(), request);
    }

    @ExceptionHandler(SemRoleAliancaException.class)
    public ResponseEntity<?> handleSemRoleAlianca(SemRoleAliancaException ex, WebRequest request) {
        Problem problem = Problem.createProblemMsgGenerica(HttpStatus.FORBIDDEN, ProblemType.ACESSO_NEGADO, ex.getMessage(),
                ex.getExceptionType(), ex.getContextToken());
        return handleExceptionInternal(ex, problem, new HttpHeaders(), HttpStatus.FORBIDDEN, request);
    }

    @ExceptionHandler(AcessoNegadoException.class)
    public ResponseEntity<?> handleAcessoNegado(AcessoNegadoException ex, WebRequest request) {
        Problem problem = Problem.createProblemMsgGenerica(HttpStatus.FORBIDDEN, ProblemType.ACESSO_NEGADO, ex.getMessage(),
                ex.getExceptionType(), ex.getContextToken());
        return handleExceptionInternal(ex, problem, new HttpHeaders(), HttpStatus.FORBIDDEN, request);
    }

    @ExceptionHandler(SemPermissaoException.class)
    public ResponseEntity<?> handleSemPermissao(SemPermissaoException ex, WebRequest request) {
        Problem problem = Problem.createProblemMsgGenerica(HttpStatus.FORBIDDEN, ProblemType.ACESSO_NEGADO, ex.getMessage(),
                ex.getExceptionType(), ex.getContextToken());
        return handleExceptionInternal(ex, problem, new HttpHeaders(), HttpStatus.FORBIDDEN, request);
    }

    @ExceptionHandler(PongException.class)
    public ResponseEntity<?> handlePongException(PongException ex, WebRequest request) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ProblemType problemType = ProblemType.VIOLACAO_REGRA_NEGOCIO;
        String detail = ex.getMessage();
        Problem problem = Problem.createBuilder(status, problemType, detail, ExceptionCode.PONG_EXCEPTION, ExceptionType.ERROR, ex.getContextToken(),
                detail);
        return handleExceptionInternal(ex, problem, new HttpHeaders(), status, request);
    }

    @ExceptionHandler(EntidadeNaoEncontradaException.class)
    public ResponseEntity<?> handleEntidadeNaoEncontrada(EntidadeNaoEncontradaException ex, WebRequest request) {
        Problem problem = Problem.createProblemRecursoNaoEncontrado(ex);
        return handleExceptionInternal(ex, problem, new HttpHeaders(), problem.getStatus(), request);
    }

    @ExceptionHandler(RegistroNaoEncontradoException.class)
    public ResponseEntity<?> handleRegistroNaoEncontrado(RegistroNaoEncontradoException ex, WebRequest request) {
        Problem problem = Problem.createProblemRecursoNaoEncontrado(ex);
        return handleExceptionInternal(ex, problem, new HttpHeaders(), problem.getStatus(), request);
    }

    @ExceptionHandler(PreCondicaoFalhouException.class)
    public ResponseEntity<?> handlePreCondicaoFalhou(PreCondicaoFalhouException ex, WebRequest request) {
        HttpStatus status = HttpStatus.PRECONDITION_FAILED;
        String detail = ex.getMessage();
        Problem problem = Problem.createBuilder(status, ProblemType.VIOLACAO_REGRA_NEGOCIO, detail,
                ExceptionCode.VIOLACAO_REGRA_NEGOCIO, ExceptionType.ERROR, null, detail);
        return handleExceptionInternal(ex, problem, new HttpHeaders(), status, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request) {
        Problem problem = Problem.createProblemViolacaoRegraNegocio(ex);
        return handleExceptionInternal(ex, problem, new HttpHeaders(), problem.getStatus(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUncaught(Exception ex, WebRequest request) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        ProblemType problemType = ProblemType.ERRO_INESPERADO;
        String detail = "Ocorreu um erro interno no servidor. Tente novamente ou contate o suporte.";

        Problem problem = Problem.createBuilder(status, problemType, detail, ExceptionCode.ERRO_INESPERADO, ExceptionType.ERROR, null,
                Problem.MSG_ERRO_GENERICA_USUARIO_FINAL);

        return handleExceptionInternal(ex, problem, new HttpHeaders(), status, request);
    }
}
