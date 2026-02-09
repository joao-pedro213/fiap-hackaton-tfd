package com.postech.servicosolicitacao.dto;

import com.postech.servicosolicitacao.entity.StatusSolicitacao;

import java.time.LocalDateTime;
import java.util.UUID;

public record SolicitacaoResponse(
        UUID id,
        PacienteResponse paciente,
        String justificativa,
        boolean criadoPorOperador,
        StatusSolicitacao status,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
