package com.street.pong.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.street.pong.dto.usuario.UsuarioResponse;

public record AuthResponse(
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("refresh_token") String refreshToken,
        @JsonProperty("context_token") String contextToken,
        @JsonProperty("expires_in") int expiresIn,
        @JsonProperty("token_type") String tokenType,
        @JsonProperty("usuario") UsuarioResponse usuario
) {
    public static AuthResponse of(String accessToken, String refreshToken, String contextToken, UsuarioResponse usuario) {
        return new AuthResponse(accessToken, refreshToken, contextToken, 3600, "Bearer", usuario);
    }
}
