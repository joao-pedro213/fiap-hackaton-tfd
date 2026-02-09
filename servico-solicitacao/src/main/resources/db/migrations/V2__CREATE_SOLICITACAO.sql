CREATE TABLE solicitacao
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
