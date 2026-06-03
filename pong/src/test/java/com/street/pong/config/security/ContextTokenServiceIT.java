package com.street.pong.config.security;

import com.street.pong.AbstractIntegrationIT;
import com.street.pong.config.SessionData;
import com.street.pong.enums.TipoUsuario;
import org.assertj.core.api.SoftAssertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ContextTokenServiceIT extends AbstractIntegrationIT {

    @Autowired
    private ContextTokenService contextTokenService;

    @Test
    public void generateContextToken() {
        String token = contextTokenService.generateContextToken("andre@test.com", TipoUsuario.ADMIN);
        assertThat(token).isNotBlank();
    }

    @Test
    public void validateContextToken() {
        String token = contextTokenService.generateContextToken("andre@test.com", TipoUsuario.ADMIN);

        ContextTokenResponse response = contextTokenService.validateContextToken(token);
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(response.username()).isEqualTo("andre@test.com");
            s.assertThat(response.tipoUsuario()).isEqualTo("A");
        });
    }

    @Test
    public void leiaEColocaNaThread() {
        String token = contextTokenService.generateContextToken("andre@test.com", TipoUsuario.ADMIN);
        contextTokenService.leiaEColocaNaThread(token);

        SessionData sessionData = UserContext.getSessionData();
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(sessionData).isNotNull();
            s.assertThat(sessionData.username()).isEqualTo("andre@test.com");
            s.assertThat(sessionData.tipoUsuario()).isEqualTo("A");
        });

        UserContext.clear();
    }
}
