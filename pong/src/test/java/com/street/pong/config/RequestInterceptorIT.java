package com.street.pong.config;

import com.street.pong.AbstractIntegrationIT;
import com.street.pong.config.security.UserContext;
import com.street.pong.exception.SemTokenException;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class RequestInterceptorIT extends AbstractIntegrationIT {

    @Autowired
    private RequestInterceptor requestInterceptor;

    @SneakyThrows
    @Test
    public void pathPublicoRetornaTrue() {
        for (String path : new String[]{"/login", "/refresh", "/health", "/version", "/logout",
                "/api/v0/usuarios/create"}) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
            boolean result = requestInterceptor.preHandle(request, new MockHttpServletResponse(), new Object());
            assertThat(result).as("path público deve retornar true: %s", path).isTrue();
        }
    }

    @SneakyThrows
    @Test(expectedExceptions = SemTokenException.class,
            expectedExceptionsMessageRegExp = "access_token não informado")
    public void pathProtegidoSemAuthorizationLancaException() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v0/usuarios/");
        requestInterceptor.preHandle(request, new MockHttpServletResponse(), new Object());
    }

    @SneakyThrows
    @Test(expectedExceptions = SemTokenException.class,
            expectedExceptionsMessageRegExp = "contextToken não informado")
    public void pathProtegidoSemContextTokenLancaException() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v0/usuarios/");
        request.addHeader("Authorization", "Bearer token-qualquer");
        requestInterceptor.preHandle(request, new MockHttpServletResponse(), new Object());
    }

    @SneakyThrows
    @Test
    public void afterCompletionLimpaUserContext() {
        UserContext.setSessionData(new SessionData("user", "A"));
        requestInterceptor.afterCompletion(
                new MockHttpServletRequest(), new MockHttpServletResponse(), new Object(), null);
        assertThat(UserContext.getSessionData()).isNull();
    }
}
