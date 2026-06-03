package com.street.pong.config.security;

import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;

public record ContextTokenResponse(
        String sub,
        String iss,
        String username,
        String tipoUsuario,
        Instant iat,
        Instant exp,
        String jti
) {
    public static ContextTokenResponse of(Jwt jwt) {
        return new ContextTokenResponse(
                jwt.getClaimAsString("sub"),
                jwt.getClaimAsString("iss"),
                jwt.getClaimAsString("username"),
                jwt.getClaimAsString("tipoUsuario"),
                jwt.getIssuedAt(),
                jwt.getExpiresAt(),
                jwt.getClaimAsString("jti")
        );
    }
}
