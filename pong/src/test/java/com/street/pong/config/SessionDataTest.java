package com.street.pong.config;

import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

public class SessionDataTest {

    @Test
    public void sessionData() {
        SessionData data = new SessionData("andre@test.com", "A");
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(data.username()).isEqualTo("andre@test.com");
            s.assertThat(data.tipoUsuario()).isEqualTo("A");
        });
    }
}
