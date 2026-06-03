package com.street.pong.config.security;

import com.street.pong.config.SessionData;
import com.street.pong.enums.TipoUsuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ContextTokenService {

    private static final String ISSUER = "streetpong";

    private final JwtEncoder encoder;
    private final JwtDecoder decoder;

    public String generateContextToken(String username, TipoUsuario tipoUsuario) {
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(username + "_" + now.toEpochMilli())
                .issuer(ISSUER)
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofHours(24)))
                .subject(username)
                .claim("username", username)
                .claim("tipoUsuario", tipoUsuario.getCodigo())
                .build();

        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    public ContextTokenResponse validateContextToken(String token) {
        Jwt jwt = decoder.decode(token);
        return ContextTokenResponse.of(jwt);
    }

    public void leiaEColocaNaThread(String contextToken) {
        Jwt jwt = decoder.decode(contextToken);

        final String username = jwt.getClaimAsString("username");
        final String tipoUsuario = jwt.getClaimAsString("tipoUsuario");

        UserContext.setSessionData(new SessionData(username, tipoUsuario));
    }
}
