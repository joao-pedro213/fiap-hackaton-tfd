CREATE TABLE paciente
(
    id                   UUID PRIMARY KEY,
    cpf                  VARCHAR(14)  NOT NULL,
    rg                   VARCHAR(20)  NOT NULL,
    nome                 VARCHAR(255) NOT NULL,
    data_nascimento      DATE         NOT NULL,
    telefone             VARCHAR(15),
    email                VARCHAR(255),
    municipio_residencia VARCHAR(7)   NOT NULL,
    data_criacao         TIMESTAMP    NOT NULL,
    criado_por           VARCHAR(255) NOT NULL,
    data_atualizacao     TIMESTAMP    NOT NULL,
    atualizado_por       VARCHAR(255) NOT NULL
);
