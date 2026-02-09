DELETE FROM historico_solicitacao;
DELETE FROM solicitacao;
DELETE FROM paciente;

INSERT INTO paciente (id, cpf, rg, nome, data_nascimento, telefone, email, municipio_residencia, data_criacao, criado_por, data_atualizacao, atualizado_por)
VALUES ('a1b2c3d4-e5f6-7890-abcd-ef1234567890', '123.456.789-00', 'MG-12.345.678', 'Maria Silva', '1990-05-15', '(11) 99999-8888', 'maria@email.com', '3106200', '2026-01-01 10:00:00', 'user-sub-123', '2026-01-01 10:00:00', 'user-sub-123');

INSERT INTO paciente (id, cpf, rg, nome, data_nascimento, telefone, email, municipio_residencia, data_criacao, criado_por, data_atualizacao, atualizado_por)
VALUES ('b2c3d4e5-f6a7-8901-bcde-f12345678901', '987.654.321-00', 'SP-98.765.432', 'João Santos', '1985-10-20', '(21) 98888-7777', 'joao@email.com', '3550308', '2026-01-02 11:00:00', 'user-sub-456', '2026-01-02 11:00:00', 'user-sub-456');
