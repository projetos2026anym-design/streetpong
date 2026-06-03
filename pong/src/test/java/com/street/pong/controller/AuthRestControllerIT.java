package com.street.pong.controller;

import com.street.pong.AbstractIntegrationIT;
import com.street.pong.config.security.AccessTokenService;
import com.street.pong.dto.auth.AuthRequest;
import com.street.pong.dto.auth.RefreshRequest;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.Test;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class AuthRestControllerIT extends AbstractIntegrationIT {

    private static final String BASE_URL = "/api/v0/auth";

    @Autowired
    private AccessTokenService accessTokenService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @SneakyThrows
    @Test
    public void loginSucesso() {
        var request = new AuthRequest("andrefranco001@gmail.com", "Street@2026");
        postRequest(BASE_URL + "/login", objectMapper.writeValueAsString(request), getStatus().isOk(), null)
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.refresh_token").isNotEmpty())
                .andExpect(jsonPath("$.context_token").isNotEmpty())
                .andExpect(jsonPath("$.token_type").value("Bearer"))
                .andExpect(jsonPath("$.expires_in").value(3600))
                .andExpect(jsonPath("$.usuario.email").value("andrefranco001@gmail.com"));
    }

    @SneakyThrows
    @Test
    public void loginSenhaErrada() {
        var request = new AuthRequest("andrefranco001@gmail.com", "senhaErrada");
        postRequest(BASE_URL + "/login", objectMapper.writeValueAsString(request), getStatus().isUnauthorized(), null)
                .andExpect(jsonPath("$.detail").value("Email ou senha inválidos."));
    }

    @SneakyThrows
    @Test
    public void loginEmailNaoEncontrado() {
        var request = new AuthRequest("naoexiste@test.com", "Teste@123");
        postRequest(BASE_URL + "/login", objectMapper.writeValueAsString(request), getStatus().isUnauthorized(), null)
                .andExpect(jsonPath("$.detail").value("Email ou senha inválidos."));
    }

    @SneakyThrows
    @Test
    public void loginBodyInvalido() {
        postRequest(BASE_URL + "/login", "{}", getStatus().isBadRequest(), null);
    }

    @SneakyThrows
    @Test
    public void refreshSucesso() {
        Usuario usuario = usuarioRepository.findByEmail("andrefranco001@gmail.com");
        String refreshToken = accessTokenService.generateRefreshToken(usuario.getUuid(), usuario.getEmail());

        var request = new RefreshRequest(refreshToken);
        postRequest(BASE_URL + "/refresh", objectMapper.writeValueAsString(request), getStatus().isOk(), null)
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.refresh_token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.email").value(usuario.getEmail()));
    }

    @SneakyThrows
    @Test
    public void refreshComAccessTokenLancaErro() {
        Usuario usuario = usuarioRepository.findByEmail("andrefranco001@gmail.com");
        String accessToken = accessTokenService.generateAccessToken(usuario.getUuid(), usuario.getEmail(), usuario.getTipoUsuario());

        var request = new RefreshRequest(accessToken);
        postRequest(BASE_URL + "/refresh", objectMapper.writeValueAsString(request), getStatus().isUnauthorized(), null);
    }
}
