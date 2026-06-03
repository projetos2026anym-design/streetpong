package com.street.pong.service;

import com.street.pong.dto.usuario.UsuarioCadastroEditRequest;
import com.street.pong.dto.usuario.UsuarioCadastroRequest;
import com.street.pong.enums.TipoUsuario;
import com.street.pong.exception.EntidadeNaoEncontradaException;
import com.street.pong.exception.PreCondicaoFalhouException;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import com.street.pong.utils.CpfUtils;
import com.street.pong.validator.usuario.UsuarioValidator;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Service
public class UsuarioService extends SuperService<Usuario, UUID, UsuarioRepository> {

    private final UsuarioValidator usuarioValidator;
    private final FileStorageService fileStorageService;

    public UsuarioService(UsuarioRepository repository,
                          UsuarioValidator usuarioValidator,
                          FileStorageService fileStorageService) {
        super(repository);
        this.usuarioValidator = usuarioValidator;
        this.fileStorageService = fileStorageService;
    }

    public void createUser(UsuarioCadastroRequest request, @Nullable MultipartFile foto) {
        usuarioValidator.validateNovoUsuario(repository.findByEmail(request.email()));

        if (repository.findByCpf(CpfUtils.limpaCPF(request.cpf())) != null) {
            throw new PreCondicaoFalhouException("Já existe um usuário cadastrado com este CPF.");
        }

        Usuario usuario = save(Usuario.of(request));

        if (foto != null && !foto.isEmpty()) {
            String caminho = fileStorageService.store(foto, "usuarios", usuario.getUuid().toString());
            usuario.definirFoto(caminho);
            save(usuario);
        }
    }

    public Usuario findOrFail(UUID uuid) {
        return repository.findById(uuid)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário", true));
    }

    public void editUser(UUID uuid, UsuarioCadastroEditRequest request, @Nullable MultipartFile foto) {
        Usuario usuario = findOrFail(uuid);
        if (!usuario.getEmail().equalsIgnoreCase(request.email())) {
            usuarioValidator.validateNovoUsuario(repository.findByEmail(request.email()));
        }

        usuario.alterarNome(request.nome());
        usuario.alterarEmail(request.email());
        usuario.alterarTelefone(request.telefone());

        if (request.novaSenha() != null && !request.novaSenha().isBlank()) {
            usuario.alterarSenha(request.novaSenha());
        }

        save(usuario);

        if (foto != null && !foto.isEmpty()) {
            String caminho = fileStorageService.store(foto, "usuarios", usuario.getUuid().toString());
            usuario.definirFoto(caminho);
            save(usuario);
        }
    }

    public List<Usuario> listarPorTipo(TipoUsuario tipo) {
        return repository.findByTipoUsuario(tipo);
    }

    public @Nullable Path getFotoPath(UUID uuid) {
        return repository.findById(uuid)
                .filter(u -> u.getFotoCaminho() != null)
                .map(u -> fileStorageService.resolveFull(u.getFotoCaminho()))
                .orElse(null);
    }

    public String getFotoContentType(Path path) {
        return fileStorageService.detectContentType(path);
    }

}
