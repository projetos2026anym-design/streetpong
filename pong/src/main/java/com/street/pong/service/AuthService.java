package com.street.pong.service;

import com.street.pong.config.exception.ExceptionType;
import com.street.pong.config.security.AccessTokenService;
import com.street.pong.config.security.ContextTokenService;
import com.street.pong.dto.auth.AuthRequest;
import com.street.pong.dto.auth.AuthResponse;
import com.street.pong.dto.auth.RefreshRequest;
import com.street.pong.dto.usuario.UsuarioResponse;
import com.street.pong.exception.SemPermissaoException;
import com.street.pong.exception.UsuarioSemPermissaoException;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

import static com.street.pong.utils.PasswordUtils.matches;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final AccessTokenService accessTokenService;
    private final ContextTokenService contextTokenService;
    private final UsuarioService usuarioService;

    public AuthResponse login(AuthRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email());

        if (usuario == null || !matches(request.senha(), usuario.getSenha())) {
            throw new UsuarioSemPermissaoException("Email ou senha inválidos.", ExceptionType.ERROR);
        }

        if (!usuario.getStatus().isAtivo()) {
            throw new SemPermissaoException("Usuário inativo ou bloqueado.", ExceptionType.ERROR);
        }

        return gerarTokens(usuario);
    }

    public AuthResponse refresh(RefreshRequest request) {
        Jwt jwt = accessTokenService.validateRefreshToken(request.refreshToken());

        String email = jwt.getClaimAsString("email");
        Usuario usuario = usuarioRepository.findByEmail(email);

        if (usuario == null || !usuario.getStatus().isAtivo()) {
            throw new SemPermissaoException("Usuário inativo ou bloqueado.", ExceptionType.ERROR);
        }

        return gerarTokens(usuario);
    }

    private AuthResponse gerarTokens(Usuario usuario) {
        String accessToken = accessTokenService.generateAccessToken(
                usuario.getUuid(), usuario.getEmail(), usuario.getTipoUsuario());
        String refreshToken = accessTokenService.generateRefreshToken(
                usuario.getUuid(), usuario.getEmail());
        String contextToken = contextTokenService.generateContextToken(
                usuario.getEmail(), usuario.getTipoUsuario());

        Path fotoPath = usuarioService.getFotoPath(usuario.getUuid());
        UsuarioResponse usuarioResponse = UsuarioResponse.of(usuario, fotoPath);

        return AuthResponse.of(accessToken, refreshToken, contextToken, usuarioResponse);
    }
}
