package com.street.pong.service;

import com.street.pong.AbstractIntegrationIT;
import com.street.pong.config.security.AccessTokenService;
import com.street.pong.dto.auth.AuthRequest;
import com.street.pong.dto.auth.AuthResponse;
import com.street.pong.dto.auth.RefreshRequest;
import com.street.pong.exception.SemPermissaoException;
import com.street.pong.exception.UsuarioSemPermissaoException;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import org.assertj.core.api.SoftAssertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class AuthServiceIT extends AbstractIntegrationIT {

    @Autowired
    private AuthService authService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AccessTokenService accessTokenService;

    @Test
    public void loginSucesso() {
        var request = new AuthRequest("andrefranco001@gmail.com", "Street@2026");
        AuthResponse response = authService.login(request);

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(response.accessToken()).isNotBlank();
            s.assertThat(response.refreshToken()).isNotBlank();
            s.assertThat(response.contextToken()).isNotBlank();
            s.assertThat(response.tokenType()).isEqualTo("Bearer");
            s.assertThat(response.expiresIn()).isEqualTo(3600);
            s.assertThat(response.usuario().email()).isEqualTo("andrefranco001@gmail.com");
        });
    }

    @Test(expectedExceptions = UsuarioSemPermissaoException.class,
            expectedExceptionsMessageRegExp = "Email ou senha inválidos.")
    public void loginSenhaErrada() {
        authService.login(new AuthRequest("andrefranco001@gmail.com", "senhaErrada"));
    }

    @Test(expectedExceptions = UsuarioSemPermissaoException.class,
            expectedExceptionsMessageRegExp = "Email ou senha inválidos.")
    public void loginEmailNaoEncontrado() {
        authService.login(new AuthRequest("naoexiste@test.com", "Street@2026"));
    }

    @Test(expectedExceptions = SemPermissaoException.class,
            expectedExceptionsMessageRegExp = "Usuário inativo ou bloqueado.")
    public void loginUsuarioBloqueado() {
        Usuario nicolas = usuarioRepository.findByEmail("nicolastamashiro@streetpongcom");
        nicolas.bloquear();
        usuarioRepository.save(nicolas);

        authService.login(new AuthRequest("nicolastamashiro@streetpongcom", "Street@2026"));
    }

    @Test
    public void refreshSucesso() {
        Usuario usuario = usuarioRepository.findByEmail("andrefranco001@gmail.com");
        String refreshToken = accessTokenService.generateRefreshToken(usuario.getUuid(), usuario.getEmail());

        AuthResponse response = authService.refresh(new RefreshRequest(refreshToken));

        SoftAssertions.assertSoftly(s -> {
            s.assertThat(response.accessToken()).isNotBlank();
            s.assertThat(response.refreshToken()).isNotBlank();
            s.assertThat(response.usuario().email()).isEqualTo(usuario.getEmail());
        });
    }

    @Test(expectedExceptions = SemPermissaoException.class,
            expectedExceptionsMessageRegExp = "Usuário inativo ou bloqueado.")
    public void refreshUsuarioBloqueado() {
        Usuario nicolas = usuarioRepository.findByEmail("nicolastamashiro@streetpongcom");
        String refreshToken = accessTokenService.generateRefreshToken(nicolas.getUuid(), nicolas.getEmail());

        nicolas.bloquear();
        usuarioRepository.save(nicolas);

        authService.refresh(new RefreshRequest(refreshToken));
    }
}
