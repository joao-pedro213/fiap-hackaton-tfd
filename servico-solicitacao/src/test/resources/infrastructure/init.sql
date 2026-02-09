CREATE TABLE IF NOT EXISTS paciente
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

CREATE TABLE IF NOT EXISTS solicitacao
(
    id                  UUID PRIMARY KEY,
    paciente_id         UUID         NOT NULL REFERENCES paciente (id),
    justificativa       TEXT         NOT NULL,
    criado_por_operador BOOLEAN      NOT NULL,
    status              VARCHAR(30)  NOT NULL,
    data_criacao        TIMESTAMP    NOT NULL,
    criado_por          VARCHAR(255) NOT NULL,
    data_atualizacao    TIMESTAMP    NOT NULL,
    atualizado_por      VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS historico_solicitacao
(
    id             UUID PRIMARY KEY,
    solicitacao_id UUID      NOT NULL REFERENCES solicitacao (id),
    usuario_sub    VARCHAR(255),
    status         VARCHAR(30),
    observacao     TEXT,
    data           TIMESTAMP NOT NULL
);
