package com.street.pong.config;

import com.street.pong.config.exception.ExceptionType;
import com.street.pong.config.security.AccessTokenService;
import com.street.pong.config.security.Alianca;
import com.street.pong.config.security.ContextTokenService;
import com.street.pong.config.security.UserContext;
import com.street.pong.exception.SemRoleAliancaException;
import com.street.pong.exception.SemTokenException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RequestInterceptor implements HandlerInterceptor {

    private static final String CONTEXT_TOKEN = "contextToken";
    private static final String BEARER_PREFIX = "Bearer ";

    private static final List<String> PUBLIC_PATHS = List.of(
            "/version", "/health", "/error", "/login", "/refresh", "/logout",
            "/usuarios/create"
    );

    private final ContextTokenService contextTokenService;
    private final AccessTokenService accessTokenService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String requestURI = request.getRequestURI();

        if (isPublicEndPoint(requestURI)) return true;

        validateHeaders(request);
        accessTokenService.validateAccessToken(extractBearerToken(request));
        setSessionData(request);
        verificarAlianca(handler);

        log.debug("RequestURI::{}", requestURI);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private static void validateHeaders(HttpServletRequest request) {
        if (request.getHeader("Authorization") == null) {
            throw new SemTokenException("access_token não informado", ExceptionType.ERROR);
        }
        if (request.getHeader(CONTEXT_TOKEN) == null) {
            throw new SemTokenException("contextToken não informado", ExceptionType.ERROR);
        }
    }

    private static String extractBearerToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith(BEARER_PREFIX)) {
            return authorization.substring(BEARER_PREFIX.length());
        }
        return authorization;
    }

    private static boolean isPublicEndPoint(String uri) {
        return PUBLIC_PATHS.stream().anyMatch(uri::contains);
    }

    private void setSessionData(HttpServletRequest request) {
        final String contextToken = request.getHeader(CONTEXT_TOKEN);
        if (contextToken != null && !contextToken.isEmpty()) {
            contextTokenService.leiaEColocaNaThread(contextToken);
        }
    }

    private static void verificarAlianca(Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) return;

        Alianca alianca = handlerMethod.getMethodAnnotation(Alianca.class);
        if (alianca == null) return;

        String tipoUsuario = UserContext.getSessionData().tipoUsuario();
        boolean temPermissao = Arrays.stream(alianca.value())
                .anyMatch(tipo -> tipo.getCodigo().equals(tipoUsuario));

        if (!temPermissao) {
            throw new SemRoleAliancaException("Sem permissão para acessar este recurso", null);
        }
    }
}
