package com.street.pong.controller;

import com.street.pong.config.security.Alianca;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.street.pong.dto.usuario.UsuarioCadastroEditRequest;
import com.street.pong.dto.usuario.UsuarioCadastroRequest;
import com.street.pong.dto.usuario.UsuarioResponse;
import com.street.pong.enums.TipoUsuario;
import com.street.pong.exception.DadosInvalidosException;
import com.street.pong.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Tag(name = "Usuários", description = "Gerenciamento de usuários")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v0/usuarios")
public class UsuarioRestController {

    private final UsuarioService usuarioService;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @Operation(summary = "Cria um novo usuário", description = "Cadastra o usuário com dados obrigatórios e foto opcional.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> createUsuario(
            @Valid @RequestPart("dados") UsuarioCadastroRequest dados,
            @RequestPart(value = "foto", required = false) MultipartFile foto) {
        usuarioService.createUser(dados, foto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Edita dados do usuário", description = "Atualiza nome, email, telefone, foto e senha (opcional) do usuário.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    @Alianca({TipoUsuario.ADMIN, TipoUsuario.PROFESSOR, TipoUsuario.ALUNO, TipoUsuario.FUNCIONARIO})
    @PutMapping(value = "/{uuid}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> editUsuario(
            @PathVariable UUID uuid,
            @RequestPart("dados") String dadosJson,
            @RequestPart(value = "foto", required = false) MultipartFile foto) throws IOException {
        UsuarioCadastroEditRequest dados = objectMapper.readValue(dadosJson, UsuarioCadastroEditRequest.class);
        Set<ConstraintViolation<UsuarioCadastroEditRequest>> violations = validator.validate(dados);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .sorted()
                    .findFirst()
                    .orElse("Dados inválidos");
            throw new DadosInvalidosException(message);
        }
        usuarioService.editUser(uuid, dados, foto);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Lista alunos", description = "Retorna todos os usuários com tipo ALUNO.")
    @ApiResponse(responseCode = "200", description = "Lista retornada")
    @Alianca({TipoUsuario.ADMIN, TipoUsuario.FUNCIONARIO})
    @GetMapping("/alunos")
    public ResponseEntity<List<UsuarioResponse>> listarAlunos() {
        List<UsuarioResponse> alunos = usuarioService.listarPorTipo(TipoUsuario.ALUNO)
                .stream()
                .map(u -> UsuarioResponse.of(u, usuarioService.getFotoPath(u.getUuid())))
                .toList();
        return ResponseEntity.ok(alunos);
    }

    @Operation(summary = "Busca foto do usuário", description = "Retorna a imagem de perfil do usuário pelo UUID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Foto retornada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Foto não encontrada")
    })
    @Alianca({TipoUsuario.ADMIN, TipoUsuario.PROFESSOR, TipoUsuario.FUNCIONARIO,  TipoUsuario.ALUNO})
    @GetMapping("/{userUUID}/foto")
    public ResponseEntity<Resource> getFoto(@PathVariable UUID userUUID) {
        Path fotoPath = usuarioService.getFotoPath(userUUID);
        if (fotoPath == null || !fotoPath.toFile().exists()) {
            return ResponseEntity.notFound().build();
        }
        String contentType = usuarioService.getFotoContentType(fotoPath);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(new FileSystemResource(fotoPath));
    }

}
