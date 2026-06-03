package com.street.pong.config.security;

import com.street.pong.AbstractIntegrationIT;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class AccessTokenServiceIT extends AbstractIntegrationIT {

    @Autowired
    private AccessTokenService accessTokenService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private Usuario usuario() {
        return usuarioRepository.findByEmail("andrefranco001@gmail.com");
    }

    @Test
    public void generateAccessToken() {
        Usuario u = usuario();
        String token = accessTokenService.generateAccessToken(u.getUuid(), u.getEmail(), u.getTipoUsuario());
        assertThat(token).isNotBlank();
    }

    @Test
    public void validateAccessToken() {
        Usuario u = usuario();
        String token = accessTokenService.generateAccessToken(u.getUuid(), u.getEmail(), u.getTipoUsuario());

        Jwt jwt = accessTokenService.validateAccessToken(token);
        assertThat(jwt.getSubject()).isEqualTo(u.getUuid().toString());
    }

    @Test
    public void generateRefreshToken() {
        Usuario u = usuario();
        String token = accessTokenService.generateRefreshToken(u.getUuid(), u.getEmail());
        assertThat(token).isNotBlank();
    }

    @Test
    public void validateRefreshToken() {
        Usuario u = usuario();
        String token = accessTokenService.generateRefreshToken(u.getUuid(), u.getEmail());

        Jwt jwt = accessTokenService.validateRefreshToken(token);
        assertThat(jwt.getSubject()).isEqualTo(u.getUuid().toString());
    }

    @Test(expectedExceptions = JwtException.class,
            expectedExceptionsMessageRegExp = "Token inválido: não é um refresh token")
    public void validateRefreshTokenComAccessTokenLancaException() {
        Usuario u = usuario();
        String accessToken = accessTokenService.generateAccessToken(u.getUuid(), u.getEmail(), u.getTipoUsuario());
        accessTokenService.validateRefreshToken(accessToken);
    }
}
