# Convenções de Controller

## Status HTTP por operação

| Operação         | Método HTTP | Status de sucesso | `ResponseEntity`                                      |
|------------------|-------------|-------------------|-------------------------------------------------------|
| Criar recurso    | `POST`      | `201 Created`     | `ResponseEntity.status(HttpStatus.CREATED).body(...)` |
| Criar sem corpo  | `POST`      | `201 Created`     | `ResponseEntity.status(HttpStatus.CREATED).build()`   |
| Buscar um        | `GET`       | `200 OK`          | `ResponseEntity.ok(response)`                         |
| Listar           | `GET`       | `200 OK`          | `ResponseEntity.ok(lista)`                            |
| Atualizar total  | `PUT`       | `200 OK`          | `ResponseEntity.ok(response)`                         |
| Atualizar parcial| `PATCH`     | `200 OK`          | `ResponseEntity.ok(response)`                         |
| Deletar          | `DELETE`    | `204 No Content`  | `ResponseEntity.noContent().build()`                  |
| Login / token    | `POST`      | `200 OK`          | `ResponseEntity.ok(response)`                         |

## Estrutura obrigatória

```java
@Tag(name = "NomeRecurso", description = "Descrição do domínio")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v0/recurso")
public class RecursoController {

    @Operation(summary = "Título curto do endpoint", description = "O que retorna, filtros e regras relevantes.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recurso criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    @PostMapping
    public ResponseEntity<RecursoResponse> criar(@Valid @RequestBody RecursoRequest request) { ... }
}
```

## Regras

- Todo controller anota `@Tag` na classe.
- Todo endpoint anota `@Operation` + `@ApiResponses`.
- `@ApiResponses` inclui sempre o status de sucesso **e** os erros esperados (`400`, `404`, `403`, `412` conforme o caso).
- Nunca retornar `200` em criação — sempre `201`.
- Nunca retornar corpo em deleção — sempre `204` sem body.
- Endpoints que recebem `MultipartFile` usam `consumes = MediaType.MULTIPART_FORM_DATA_VALUE` e `@RequestPart` (não `@RequestBody`).
- Validação de entrada: `@Valid` obrigatório em `@RequestBody` e `@RequestPart("dados")`.

## Erros mapeados pelo ApiExceptionHandler

| Exceção                        | Status HTTP |
|-------------------------------|-------------|
| `DadosInvalidosException`     | `400`       |
| `EntidadeNaoEncontradaException` | `404`    |
| `RegistroNaoEncontradoException` | `404`    |
| `SemPermissaoException`       | `403`       |
| `UsuarioSemPermissaoException`| `403`       |
| `SemTokenException`           | `401`       |
| `SemRoleException`            | `403`       |
| `PreCondicaoFalhouException`  | `412`       |
| `PageOptionsException`        | `400`       |

## Exemplo completo — POST 201

```java
@Operation(summary = "Cria um novo usuário", description = "Cadastra o usuário com dados obrigatórios e foto opcional.")
@ApiResponses({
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
```

## Exemplo completo — GET 200

```java
@Operation(summary = "Busca usuário por UUID", description = "Retorna os dados do usuário. Lança 404 se não encontrado.")
@ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
        @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
})
@GetMapping("/{uuid}")
public ResponseEntity<UsuarioResponse> getUsuario(@PathVariable UUID uuid) {
    return ResponseEntity.ok(usuarioService.findById(uuid));
}
```

## Exemplo completo — DELETE 204

```java
@Operation(summary = "Remove usuário", description = "Exclusão lógica — altera status para EXCLUIDO.")
@ApiResponses({
        @ApiResponse(responseCode = "204", description = "Usuário removido"),
        @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
})
@DeleteMapping("/{uuid}")
public ResponseEntity<Void> deleteUsuario(@PathVariable UUID uuid) {
    usuarioService.delete(uuid);
    return ResponseEntity.noContent().build();
}
```
