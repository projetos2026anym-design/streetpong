package com.street.pong.model;

import com.street.pong.dto.UsuarioRequest;
import com.street.pong.enums.Status;
import com.street.pong.enums.TipoUsuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Usuario extends UuidEntity {

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 14, unique = true)
    private String cpf;

    @Column(nullable = false, length = 150, unique = true)
    private String email;

    @Column(nullable = false, length = Status.MAX_LENGTH)
    private Status status;

    @Column(nullable = false, length = TipoUsuario.MAX_LENGTH)
    private TipoUsuario tipoUsuario;

    @Column(nullable = false, length = 32)
    private String senha;

    @Column(length = 8)
    private String senhaTemporaria;

    public Usuario(String nome, String cpf, String email, TipoUsuario tipoUsuario, String senha) {
        validarSenha(senha);
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.tipoUsuario = tipoUsuario;
        this.status = Status.ATIVO;
        this.senha = toMd5(senha);
    }

    public static Usuario of(UsuarioRequest request) {
        return new Usuario(request.nome(), request.cpf(), request.email(), TipoUsuario.ALUNO, request.senha());
    }

    public void alterarNome(String nome) {
        this.nome = nome;
    }

    public void alterarEmail(String email) {
        this.email = email;
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void bloquear() {
        this.status = Status.BLOQUEADO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
    }

    public void excluir() {
        this.status = Status.EXCLUIDO;
    }

    public void alterarSenha(String senha) {
        validarSenha(senha);
        this.senha = toMd5(senha);
    }

    public void definirSenhaTemporaria(String senhaTemporaria) {
        if (senhaTemporaria == null || senhaTemporaria.length() != 8) {
            throw new IllegalArgumentException("Senha temporária deve ter exatamente 8 caracteres");
        }
        this.senhaTemporaria = senhaTemporaria;
    }

    public void limparSenhaTemporaria() {
        this.senhaTemporaria = null;
    }

    private void validarSenha(String senha) {
        if (senha == null || senha.length() < 8) {
            throw new IllegalArgumentException("Senha deve ter no mínimo 8 caracteres");
        }
    }

    private String toMd5(String valor) {
        return DigestUtils.md5DigestAsHex(valor.getBytes(StandardCharsets.UTF_8));
    }
}
