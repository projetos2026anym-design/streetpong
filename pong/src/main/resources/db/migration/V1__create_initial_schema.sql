CREATE TABLE usuario (
                         uuid CHAR(36) NOT NULL,
                         nome VARCHAR2(150 CHAR) NOT NULL,
                         cpf VARCHAR2(14 CHAR) NOT NULL,
                         status VARCHAR2(1 CHAR) NOT NULL,

                         CONSTRAINT pk_usuario PRIMARY KEY (uuid),

                         CONSTRAINT uk_usuario_cpf UNIQUE (cpf),

                         CONSTRAINT ck_usuario_status CHECK (
                             status IN ('A', 'B', 'I', 'E')
                             )
);