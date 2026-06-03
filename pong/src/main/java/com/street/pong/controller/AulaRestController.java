package com.street.pong.controller;

import com.street.pong.config.security.Alianca;
import com.street.pong.dto.aula.AulaRequest;
import com.street.pong.dto.aula.AulaResponse;
import com.street.pong.enums.TipoUsuario;
import com.street.pong.model.Aula;
import com.street.pong.model.Usuario;
import com.street.pong.service.AulaService;
import com.street.pong.service.HistoricoAulaService;
import com.street.pong.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Tag(name = "Aulas", description = "Gerenciamento de aulas e inscrições")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v0/aulas")
public class AulaRestController {

    private final AulaService aulaService;
    private final UsuarioService usuarioService;
    private final HistoricoAulaService historicoAulaService;

    @Operation(summary = "Agenda uma aula")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Aula agendada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    @Alianca({TipoUsuario.ADMIN, TipoUsuario.FUNCIONARIO})
    @PostMapping
    public ResponseEntity<AulaResponse> agendar(@Valid @RequestBody AulaRequest request) {
        Usuario professor = usuarioService.findOrFail(request.uuidProfessor());
        Aula aula = aulaService.agendar(professor, request.dataHora(), request.duracaoMinutos(), request.capacidade());
        return ResponseEntity.status(HttpStatus.CREATED).body(AulaResponse.of(aula));
    }

    @Operation(summary = "Lista aulas ativas", description = "Retorna aulas ativas, com filtro opcional por período.")
    @ApiResponse(responseCode = "200", description = "Lista retornada")
    @Alianca({TipoUsuario.ADMIN, TipoUsuario.FUNCIONARIO, TipoUsuario.PROFESSOR, TipoUsuario.ALUNO})
    @GetMapping
    public ResponseEntity<List<AulaResponse>> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime ate) {
        List<Aula> aulas = (de != null && ate != null)
                ? aulaService.listarPorPeriodo(de, ate)
                : aulaService.listarAtivas();
        return ResponseEntity.ok(aulas.stream().map(AulaResponse::of).toList());
    }

    @Operation(summary = "Busca aula por UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Aula encontrada"),
            @ApiResponse(responseCode = "404", description = "Aula não encontrada")
    })
    @Alianca({TipoUsuario.ADMIN, TipoUsuario.FUNCIONARIO, TipoUsuario.PROFESSOR, TipoUsuario.ALUNO})
    @GetMapping("/{uuid}")
    public ResponseEntity<AulaResponse> buscar(@PathVariable UUID uuid) {
        return ResponseEntity.ok(AulaResponse.of(aulaService.findById(uuid)));
    }

    @Operation(summary = "Reagenda aula")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Aula reagendada"),
            @ApiResponse(responseCode = "404", description = "Aula não encontrada")
    })
    @Alianca({TipoUsuario.ADMIN, TipoUsuario.FUNCIONARIO})
    @PatchMapping("/{uuid}/reagendar")
    public ResponseEntity<AulaResponse> reagendar(
            @PathVariable UUID uuid,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataHora) {
        return ResponseEntity.ok(AulaResponse.of(aulaService.reagendar(uuid, dataHora)));
    }

    @Operation(summary = "Atribui professor à aula")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Professor atribuído"),
            @ApiResponse(responseCode = "404", description = "Aula ou professor não encontrado")
    })
    @Alianca({TipoUsuario.ADMIN, TipoUsuario.FUNCIONARIO})
    @PatchMapping("/{uuid}/professor/{uuidProfessor}")
    public ResponseEntity<AulaResponse> atribuirProfessor(
            @PathVariable UUID uuid,
            @PathVariable UUID uuidProfessor) {
        Usuario professor = usuarioService.findOrFail(uuidProfessor);
        return ResponseEntity.ok(AulaResponse.of(aulaService.atribuirProfessor(uuid, professor)));
    }

    @Operation(summary = "Cancela aula")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Aula cancelada"),
            @ApiResponse(responseCode = "404", description = "Aula não encontrada")
    })
    @Alianca({TipoUsuario.ADMIN, TipoUsuario.FUNCIONARIO})
    @PatchMapping("/{uuid}/cancelar")
    public ResponseEntity<Void> cancelar(@PathVariable UUID uuid) {
        aulaService.cancelar(uuid);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Inscreve aluno na aula")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Aluno inscrito"),
            @ApiResponse(responseCode = "404", description = "Aula ou aluno não encontrado"),
            @ApiResponse(responseCode = "412", description = "Aluno já inscrito ou capacidade máxima atingida")
    })
    @Alianca({TipoUsuario.ADMIN, TipoUsuario.FUNCIONARIO})
    @PostMapping("/{uuid}/alunos/{uuidAluno}")
    public ResponseEntity<Void> inscreverAluno(
            @PathVariable UUID uuid,
            @PathVariable UUID uuidAluno) {
        Aula aula = aulaService.findById(uuid);
        Usuario aluno = usuarioService.findOrFail(uuidAluno);
        historicoAulaService.inscrever(aula, aluno);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Remove aluno da aula")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Aluno removido"),
            @ApiResponse(responseCode = "404", description = "Aula ou aluno não encontrado"),
            @ApiResponse(responseCode = "412", description = "Aluno não está inscrito")
    })
    @Alianca({TipoUsuario.ADMIN, TipoUsuario.FUNCIONARIO})
    @DeleteMapping("/{uuid}/alunos/{uuidAluno}")
    public ResponseEntity<Void> removerAluno(
            @PathVariable UUID uuid,
            @PathVariable UUID uuidAluno) {
        Aula aula = aulaService.findById(uuid);
        Usuario aluno = usuarioService.findOrFail(uuidAluno);
        historicoAulaService.removerAluno(aula, aluno);
        return ResponseEntity.noContent().build();
    }
}
