package com.street.pong.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthResponse(
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("refresh_token") String refreshToken,
        @JsonProperty("context_token") String contextToken,
        @JsonProperty("expires_in") int expiresIn,
        @JsonProperty("token_type") String tokenType
) {
    public static AuthResponse of(String accessToken, String refreshToken, String contextToken) {
        return new AuthResponse(accessToken, refreshToken, contextToken, 3600, "Bearer");
    }
}
