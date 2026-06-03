package com.street.pong.model;

import com.street.pong.dto.usuario.UsuarioCadastroRequest;
import com.street.pong.enums.Status;
import com.street.pong.enums.TipoUsuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static com.street.pong.utils.PasswordUtils.encode;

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

    @Column(nullable = false, length = 60)
    private String senha;

    @Column(length = 8)
    private String senhaTemporaria;

    @Column(length = 20)
    private String telefone;

    @Column(length = 500)
    private String fotoCaminho;

    public Usuario(String nome, String cpf, String email, TipoUsuario tipoUsuario, String senha, String telefone) {
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.tipoUsuario = tipoUsuario;
        this.status = Status.ATIVO;
        this.senha = encode(senha);
        this.telefone = telefone;
    }

    public static Usuario of(UsuarioCadastroRequest request) {
        return new Usuario(request.nome(), request.cpf(), request.email(), TipoUsuario.ALUNO, request.senha(), request.telefone());
    }

    public void definirFoto(String fotoCaminho) {
        this.fotoCaminho = fotoCaminho;
    }

    public void alterarTelefone(String telefone) {
        this.telefone = telefone;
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
        this.senha = encode(senha);
    }

    public void definirSenhaTemporaria(String senhaTemporaria) {
        this.senhaTemporaria = senhaTemporaria;
    }

    public void limparSenhaTemporaria() {
        this.senhaTemporaria = null;
    }

}
