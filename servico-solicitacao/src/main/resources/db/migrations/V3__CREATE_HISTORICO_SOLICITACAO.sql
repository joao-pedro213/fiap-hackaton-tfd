CREATE TABLE historico_solicitacao
(
    id             UUID PRIMARY KEY,
    solicitacao_id UUID      NOT NULL REFERENCES solicitacao (id),
    usuario_sub    VARCHAR(255),
    status         VARCHAR(30),
    observacao     TEXT,
    data           TIMESTAMP NOT NULL
);
