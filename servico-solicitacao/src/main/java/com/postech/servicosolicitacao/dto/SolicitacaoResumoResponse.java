package com.postech.servicosolicitacao.dto;

import com.postech.servicosolicitacao.entity.StatusSolicitacao;

import java.time.LocalDateTime;
import java.util.UUID;

public record SolicitacaoResumoResponse(
        UUID id,
        StatusSolicitacao status,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
