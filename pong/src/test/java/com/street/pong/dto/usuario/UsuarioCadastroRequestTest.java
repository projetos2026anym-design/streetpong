package com.street.pong.dto.usuario;

import com.street.pong.SuperRecordValidator;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class UsuarioCadastroRequestTest extends SuperRecordValidator {

    private static final String CPF_VALIDO   = "110.851.399-99";
    private static final String EMAIL_VALIDO = "andre.franco@peon.moda";
    private static final String NOME_VALIDO  = "André Franco";
    private static final String SENHA_VALIDA = "Teste@12";

    // ── CPF ──────────────────────────────────────────────────────────────────

    @DataProvider
    public static Object[][] cpfInvalido() {
        return new Object[][] {
            { "11085139991", "Número de CPF inválido."    },
            { "",            "Campo cpf é obrigatório"    },
            { null,          "Campo cpf é obrigatório"    },
        };
    }

    @Test(dataProvider = "cpfInvalido")
    public void cpfInvalido(String cpf, String mensagemEsperada) {
        var request = new UsuarioCadastroRequest(cpf, EMAIL_VALIDO, NOME_VALIDO, SENHA_VALIDA, null);
        assertTrue(temViolacao(validator.validate(request), "cpf", mensagemEsperada));
    }

    // ── Email ─────────────────────────────────────────────────────────────────

    @Test
    public void emailFormatoInvalido() {
        var request = new UsuarioCadastroRequest(CPF_VALIDO, "nao-e-um-email", NOME_VALIDO, SENHA_VALIDA, null);
        var violations = validator.validate(request);
        assertFalse(violations.stream().filter(v -> v.getPropertyPath().toString().equals("email")).toList().isEmpty());
    }

    @Test
    public void emailEmBranco() {
        var request = new UsuarioCadastroRequest(CPF_VALIDO, "", NOME_VALIDO, SENHA_VALIDA, null);
        var violations = validator.validate(request);
        assertTrue(temViolacao(violations, "email", "Campo email é obrigatório"));
    }

    @Test
    public void emailNulo() {
        var request = new UsuarioCadastroRequest(CPF_VALIDO, null, NOME_VALIDO, SENHA_VALIDA, null);
        var violations = validator.validate(request);
        assertTrue(temViolacao(violations, "email", "Campo email é obrigatório"));
    }

    // ── Nome ──────────────────────────────────────────────────────────────────

    @Test
    public void nomeSemSobrenome() {
        var request = new UsuarioCadastroRequest(CPF_VALIDO, EMAIL_VALIDO, "André", SENHA_VALIDA, null);
        var violations = validator.validate(request);
        assertTrue(temViolacao(violations, "nome", "Nome deve conter pelo menos nome e sobrenome"));
    }

    @Test
    public void nomeComEspacosApenas() {
        var request = new UsuarioCadastroRequest(CPF_VALIDO, EMAIL_VALIDO, "   ", SENHA_VALIDA, null);
        var violations = validator.validate(request);
        assertTrue(temViolacao(violations, "nome", "Nome deve conter pelo menos nome e sobrenome"));
    }

    // ── Senha ─────────────────────────────────────────────────────────────────

    @DataProvider
    public static Object[][] senhaInvalida() {
        return new Object[][] {
            { "Abc@1", "Senha deve ter no mínimo 8 caracteres" },
            { "",      "Campo senha é obrigatório"             },
            { null,    "Campo senha é obrigatório"             },
        };
    }

    @Test(dataProvider = "senhaInvalida")
    public void senhaInvalida(String senha, String mensagemEsperada) {
        var request = new UsuarioCadastroRequest(CPF_VALIDO, EMAIL_VALIDO, NOME_VALIDO, senha, null);
        assertTrue(temViolacao(validator.validate(request), "senha", mensagemEsperada));
    }

    // ── Caminho feliz ─────────────────────────────────────────────────────────

    @Test
    public void requestValido() {
        var request = new UsuarioCadastroRequest(CPF_VALIDO, EMAIL_VALIDO, NOME_VALIDO, SENHA_VALIDA, null);
        var violations = validator.validate(request);
        assertTrue(violations.isEmpty(), "Request válido não deveria ter violações");
    }
}
