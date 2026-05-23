package com.street.pong.config.exception;

import lombok.Getter;

@Getter
public enum ProblemType {

    DADOS_INVALIDOS("Dados inválidos"),
    VIOLACAO_REGRA_NEGOCIO("Violação de regra de negócio"),
    RECURSO_NAO_ENCONTRADO("Recurso não encontrado"),
    ACESSO_NEGADO("Acesso negado"),
    FALHA_COMUNICACAO("Falha de comunicação"),
    RECURSO_EM_USO("Recurso em uso"),
    PARAMETRO_INVALIDO("Parâmetro inválido"),
    ERRO_INESPERADO("Erro inesperado"),
    ERRO_DE_SISTEMA("Erro de sistema"),
    CONFLITO("Conflito");

    private final String title;

    ProblemType(String title) {
        this.title = title;
    }
}
