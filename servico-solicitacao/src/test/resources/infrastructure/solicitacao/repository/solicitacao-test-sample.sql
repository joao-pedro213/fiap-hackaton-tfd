DELETE FROM historico_solicitacao;
DELETE FROM solicitacao;
DELETE FROM paciente;

INSERT INTO paciente (id, cpf, rg, nome, data_nascimento, telefone, email, municipio_residencia, data_criacao, criado_por, data_atualizacao, atualizado_por)
VALUES ('a1b2c3d4-e5f6-7890-abcd-ef1234567890', '123.456.789-00', 'MG-12.345.678', 'Maria Silva', '1990-05-15', '(11) 99999-8888', 'maria@email.com', '3106200', '2026-01-01 10:00:00', 'user-sub-123', '2026-01-01 10:00:00', 'user-sub-123');

INSERT INTO solicitacao (id, paciente_id, justificativa, criado_por_operador, status, data_criacao, criado_por, data_atualizacao, atualizado_por)
VALUES ('c3d4e5f6-a7b8-9012-cdef-234567890abc', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'Necessita tratamento especializado', false, 'SUBMETIDA', '2026-01-10 09:00:00', 'user-sub-123', '2026-01-10 09:00:00', 'user-sub-123');

INSERT INTO solicitacao (id, paciente_id, justificativa, criado_por_operador, status, data_criacao, criado_por, data_atualizacao, atualizado_por)
VALUES ('d4e5f6a7-b8c9-0123-defa-345678901bcd', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'Consulta com especialista', true, 'EM_ANALISE_MUNICIPAL', '2026-01-11 14:00:00', 'user-sub-456', '2026-01-11 14:00:00', 'user-sub-456');

INSERT INTO solicitacao (id, paciente_id, justificativa, criado_por_operador, status, data_criacao, criado_por, data_atualizacao, atualizado_por)
VALUES ('e5f6a7b8-c9d0-1234-efab-456789012cde', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'Exame não disponível no município', false, 'SUBMETIDA', '2026-01-12 08:30:00', 'user-sub-123', '2026-01-12 08:30:00', 'user-sub-123');

INSERT INTO paciente (id, cpf, rg, nome, data_nascimento, telefone, email, municipio_residencia, data_criacao, criado_por, data_atualizacao, atualizado_por)
VALUES ('b2c3d4e5-f6a7-8901-bcde-f12345678901', '987.654.321-00', 'SP-98.765.432', 'João Santos', '1985-08-20', '(21) 88888-7777', 'joao@email.com', '3550308', '2026-01-02 10:00:00', 'user-sub-789', '2026-01-02 10:00:00', 'user-sub-789');

INSERT INTO solicitacao (id, paciente_id, justificativa, criado_por_operador, status, data_criacao, criado_por, data_atualizacao, atualizado_por)
VALUES ('f6a7b8c9-d0e1-2345-fabc-567890123def', 'b2c3d4e5-f6a7-8901-bcde-f12345678901', 'Tratamento oncológico', false, 'SUBMETIDA', '2026-01-13 10:00:00', 'user-sub-789', '2026-01-13 10:00:00', 'user-sub-789');
