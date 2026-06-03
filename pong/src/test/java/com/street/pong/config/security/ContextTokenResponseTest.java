package com.street.pong.config.security;

import org.assertj.core.api.SoftAssertions;
import org.springframework.security.oauth2.jwt.Jwt;
import org.testng.annotations.Test;

import java.time.Instant;

public class ContextTokenResponseTest {

    @Test
    public void of() {
        Instant issuedAt = Instant.parse("2026-01-01T00:00:00Z");
        Instant expiresAt = Instant.parse("2026-01-02T00:00:00Z");

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .claim("sub", "user-uuid-123")
                .claim("iss", "streetpong")
                .claim("username", "andre@test.com")
                .claim("tipoUsuario", "A")
                .claim("jti", "jti-abc")
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();

        ContextTokenResponse response = ContextTokenResponse.of(jwt);

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(response.sub()).isEqualTo("user-uuid-123");
            s.assertThat(response.iss()).isEqualTo("streetpong");
            s.assertThat(response.username()).isEqualTo("andre@test.com");
            s.assertThat(response.tipoUsuario()).isEqualTo("A");
            s.assertThat(response.jti()).isEqualTo("jti-abc");
            s.assertThat(response.iat()).isEqualTo(issuedAt);
            s.assertThat(response.exp()).isEqualTo(expiresAt);
        });
    }
}
