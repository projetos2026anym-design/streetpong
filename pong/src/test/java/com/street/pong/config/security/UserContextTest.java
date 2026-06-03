package com.street.pong.config.security;

import com.street.pong.config.SessionData;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class UserContextTest {

    @AfterMethod
    public void limpar() {
        UserContext.clear();
    }

    @Test
    public void inicialmenteNulo() {
        assertThat(UserContext.getSessionData()).isNull();
    }

    @Test
    public void setAndGet() {
        UserContext.setSessionData(new SessionData("andre@test.com", "A"));

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(UserContext.getSessionData()).isNotNull();
            s.assertThat(UserContext.getSessionData().username()).isEqualTo("andre@test.com");
            s.assertThat(UserContext.getSessionData().tipoUsuario()).isEqualTo("A");
        });
    }

    @Test
    public void clearRemoveDados() {
        UserContext.setSessionData(new SessionData("andre@test.com", "A"));
        UserContext.clear();
        assertThat(UserContext.getSessionData()).isNull();
    }
}
