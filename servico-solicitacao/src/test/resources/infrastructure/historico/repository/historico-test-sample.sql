DELETE FROM historico_solicitacao;
DELETE FROM solicitacao;
DELETE FROM paciente;

INSERT INTO paciente (id, cpf, rg, nome, data_nascimento, telefone, email, municipio_residencia, data_criacao, criado_por, data_atualizacao, atualizado_por)
VALUES ('a1b2c3d4-e5f6-7890-abcd-ef1234567890', '123.456.789-00', 'MG-12.345.678', 'Maria Silva', '1990-05-15', '(11) 99999-8888', 'maria@email.com', '3106200', '2026-01-01 10:00:00', 'user-sub-123', '2026-01-01 10:00:00', 'user-sub-123');

INSERT INTO solicitacao (id, paciente_id, justificativa, criado_por_operador, status, data_criacao, criado_por, data_atualizacao, atualizado_por)
VALUES ('c3d4e5f6-a7b8-9012-cdef-234567890abc', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'Necessita tratamento especializado', false, 'EM_ANALISE_MUNICIPAL', '2026-01-10 09:00:00', 'user-sub-123', '2026-01-10 09:00:00', 'user-sub-123');

INSERT INTO solicitacao (id, paciente_id, justificativa, criado_por_operador, status, data_criacao, criado_por, data_atualizacao, atualizado_por)
VALUES ('d4e5f6a7-b8c9-0123-defa-345678901bcd', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'Consulta com especialista', true, 'SUBMETIDA', '2026-01-11 14:00:00', 'user-sub-456', '2026-01-11 14:00:00', 'user-sub-456');

INSERT INTO historico_solicitacao (id, solicitacao_id, usuario_sub, status, observacao, data)
VALUES ('f6a7b8c9-d0e1-2345-abcd-567890123def', 'c3d4e5f6-a7b8-9012-cdef-234567890abc', 'user-sub-123', 'SUBMETIDA', 'Solicitação criada', '2026-01-10 09:00:00');

INSERT INTO historico_solicitacao (id, solicitacao_id, usuario_sub, status, observacao, data)
VALUES ('a7b8c9d0-e1f2-3456-bcde-678901234ef0', 'c3d4e5f6-a7b8-9012-cdef-234567890abc', 'user-sub-456', 'EM_ANALISE_MUNICIPAL', 'Encaminhada para análise', '2026-01-11 10:00:00');

INSERT INTO historico_solicitacao (id, solicitacao_id, usuario_sub, status, observacao, data)
VALUES ('b8c9d0e1-f2a3-4567-cdef-789012345f01', 'd4e5f6a7-b8c9-0123-defa-345678901bcd', 'user-sub-456', 'SUBMETIDA', 'Solicitação criada pelo operador', '2026-01-11 14:00:00');
