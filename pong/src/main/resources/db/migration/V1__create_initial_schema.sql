CREATE OR REPLACE FUNCTION random_uuid RETURN VARCHAR2 AS
    v_guid VARCHAR2(32);
BEGIN
    v_guid := LOWER(RAWTOHEX(SYS_GUID()));
    RETURN SUBSTR(v_guid, 1, 8)  || '-' ||
           SUBSTR(v_guid, 9, 4)  || '-' ||
           SUBSTR(v_guid, 13, 4) || '-' ||
           SUBSTR(v_guid, 17, 4) || '-' ||
           SUBSTR(v_guid, 21);
END;
/

CREATE TABLE endereco (
    uuid          CHAR(36)            NOT NULL,
    logradouro    VARCHAR2(255 CHAR)  NOT NULL,
    numero        VARCHAR2(255 CHAR)  NOT NULL,
    bairro        VARCHAR2(255 CHAR)  NOT NULL,
    cidade        VARCHAR2(255 CHAR)  NOT NULL,
    estado        VARCHAR2(2 CHAR)    NOT NULL,
    cep           VARCHAR2(9 CHAR)    NOT NULL,
    complemento   VARCHAR2(255 CHAR),

    CONSTRAINT pk_endereco PRIMARY KEY (uuid),

    CONSTRAINT uk_endereco_completo UNIQUE (logradouro, numero, bairro, cidade, estado, cep)
);

CREATE TABLE usuario (
    uuid             CHAR(36)            NOT NULL,
    nome             VARCHAR2(150 CHAR)  NOT NULL,
    cpf              VARCHAR2(14 CHAR)   NOT NULL,
    status           VARCHAR2(1 CHAR)    NOT NULL,
    tipo_usuario     VARCHAR2(1 CHAR)    NOT NULL,
    senha            VARCHAR2(60 CHAR)   NOT NULL,
    senha_temporaria VARCHAR2(8 CHAR),
    email            VARCHAR2(150 CHAR)  NOT NULL,
    telefone         VARCHAR2(20 CHAR),
    foto_caminho     VARCHAR2(500 CHAR),

    CONSTRAINT pk_usuario PRIMARY KEY (uuid),

    CONSTRAINT uk_usuario_cpf UNIQUE (cpf),

    CONSTRAINT uk_usuario_email UNIQUE (email),

    CONSTRAINT ck_usuario_status CHECK (
        status IN ('A', 'B', 'I', 'E')
    ),

    CONSTRAINT ck_usuario_tipo CHECK (
        tipo_usuario IN ('A', 'L', 'P', 'F')
    ),

    CONSTRAINT ck_usuario_senha_temp CHECK (
        senha_temporaria IS NULL OR LENGTH(senha_temporaria) = 8
    )
);

CREATE TABLE telefone (
    uuid          CHAR(36)          NOT NULL,
    ddd           VARCHAR2(2 CHAR)  NOT NULL,
    numero        VARCHAR2(9 CHAR)  NOT NULL,
    usuario_id    CHAR(36)          NOT NULL,

    CONSTRAINT pk_telefone PRIMARY KEY (uuid),

    CONSTRAINT fk_telefone_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (uuid),

    CONSTRAINT uk_telefone_ddd_numero UNIQUE (ddd, numero)
);

CREATE TABLE aula (
    uuid              CHAR(36)          NOT NULL,
    uuid_professor    CHAR(36),
    data_hora         TIMESTAMP         NOT NULL,
    duracao_minutos   NUMBER(3)         NOT NULL,
    capacidade        NUMBER(3)         NOT NULL,
    status            VARCHAR2(1 CHAR)  NOT NULL,
    descricao         VARCHAR2(200 CHAR),

    CONSTRAINT pk_aula PRIMARY KEY (uuid),

    CONSTRAINT fk_aula_professor FOREIGN KEY (uuid_professor)
        REFERENCES usuario (uuid),

    CONSTRAINT ck_aula_status CHECK (
        status IN ('A', 'B', 'I', 'E')
    ),

    CONSTRAINT ck_aula_duracao CHECK (duracao_minutos > 0),
    CONSTRAINT ck_aula_capacidade CHECK (capacidade > 0)
);

CREATE TABLE historico_aula (
    uuid        CHAR(36)          NOT NULL,
    uuid_aula   CHAR(36)          NOT NULL,
    uuid_aluno  CHAR(36)          NOT NULL,
    presente    VARCHAR2(1 CHAR)         NOT NULL,
    observacao  VARCHAR2(500 CHAR),

    CONSTRAINT pk_historico_aula PRIMARY KEY (uuid),

    CONSTRAINT fk_historico_aula_aula FOREIGN KEY (uuid_aula)
        REFERENCES aula (uuid),

    CONSTRAINT fk_historico_aula_aluno FOREIGN KEY (uuid_aluno)
        REFERENCES usuario (uuid),

    CONSTRAINT uk_historico_aula_aula_aluno UNIQUE (uuid_aula, uuid_aluno),

    CONSTRAINT ck_historico_aula_presente CHECK (presente IN ('S', 'N'))
);

CREATE TABLE mensalidade (
    uuid              CHAR(36)           NOT NULL,
    uuid_usuario      CHAR(36)           NOT NULL,
    valor             NUMBER(10, 2)      NOT NULL,
    mes_referencia    NUMBER(2)          NOT NULL,
    ano_referencia    NUMBER(4)          NOT NULL,
    data_vencimento   DATE               NOT NULL,
    data_pagamento    DATE,
    status            VARCHAR2(1 CHAR)   NOT NULL,
    observacao        VARCHAR2(500 CHAR),

    CONSTRAINT pk_mensalidade PRIMARY KEY (uuid),

    CONSTRAINT fk_mensalidade_usuario FOREIGN KEY (uuid_usuario)
        REFERENCES usuario (uuid),

    CONSTRAINT ck_mensalidade_status CHECK (
        status IN ('P', 'G', 'T', 'C')
    ),

    CONSTRAINT ck_mensalidade_mes CHECK (mes_referencia BETWEEN 1 AND 12),
    CONSTRAINT ck_mensalidade_valor CHECK (valor >= 0)
);

CREATE TABLE produto (
    uuid        CHAR(36)            NOT NULL,
    nome        VARCHAR2(150 CHAR)  NOT NULL,
    preco       NUMBER(10, 2)       NOT NULL,
    estoque     NUMBER(5)           NOT NULL,
    categoria   VARCHAR2(1 CHAR)    NOT NULL,
    status      VARCHAR2(1 CHAR)    NOT NULL,
    descricao   VARCHAR2(300 CHAR),

    CONSTRAINT pk_produto PRIMARY KEY (uuid),

    CONSTRAINT ck_produto_categoria CHECK (
        categoria IN ('B', 'M', 'O')
    ),

    CONSTRAINT ck_produto_status CHECK (
        status IN ('A', 'B', 'I', 'E')
    ),

    CONSTRAINT ck_produto_estoque CHECK (estoque >= 0),
    CONSTRAINT ck_produto_preco CHECK (preco >= 0)
);

CREATE TABLE consumo (
    uuid            CHAR(36)          NOT NULL,
    uuid_usuario    CHAR(36)          NOT NULL,
    uuid_produto    CHAR(36)          NOT NULL,
    quantidade      NUMBER(5)         NOT NULL,
    valor_unitario  NUMBER(10, 2)     NOT NULL,
    valor_total     NUMBER(10, 2)     NOT NULL,
    data_hora       TIMESTAMP         NOT NULL,
    status          VARCHAR2(1 CHAR)  NOT NULL,

    CONSTRAINT pk_consumo PRIMARY KEY (uuid),

    CONSTRAINT fk_consumo_usuario FOREIGN KEY (uuid_usuario)
        REFERENCES usuario (uuid),

    CONSTRAINT fk_consumo_produto FOREIGN KEY (uuid_produto)
        REFERENCES produto (uuid),

    CONSTRAINT ck_consumo_status CHECK (
        status IN ('P', 'G', 'C')
    ),

    CONSTRAINT ck_consumo_quantidade CHECK (quantidade > 0)
);
