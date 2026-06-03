package com.street.pong.config.security;

import com.street.pong.enums.TipoUsuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccessTokenService {

    private static final String ISSUER = "streetpong";
    private static final String CLAIM_TOKEN_TYPE = "tokenType";
    private static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";

    private final JwtEncoder encoder;
    private final JwtDecoder decoder;

    public String generateAccessToken(UUID userId, String email, TipoUsuario tipoUsuario) {
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(userId + "_access_" + now.toEpochMilli())
                .issuer(ISSUER)
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofHours(1)))
                .subject(userId.toString())
                .claim("email", email)
                .claim("tipoUsuario", tipoUsuario.getCodigo())
                .claim(CLAIM_TOKEN_TYPE, TYPE_ACCESS)
                .build();

        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    public String generateRefreshToken(UUID userId, String email) {
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(userId + "_refresh_" + now.toEpochMilli())
                .issuer(ISSUER)
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofDays(7)))
                .subject(userId.toString())
                .claim("email", email)
                .claim(CLAIM_TOKEN_TYPE, TYPE_REFRESH)
                .build();

        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    public Jwt validateAccessToken(String token) {
        return decoder.decode(token);
    }

    public Jwt validateRefreshToken(String token) {
        Jwt jwt = decoder.decode(token);
        if (!TYPE_REFRESH.equals(jwt.getClaimAsString(CLAIM_TOKEN_TYPE))) {
            throw new JwtException("Token inválido: não é um refresh token");
        }
        return jwt;
    }
}
