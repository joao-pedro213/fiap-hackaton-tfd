package com.postech.servicosolicitacao.dto;

import com.postech.servicosolicitacao.entity.StatusSolicitacao;

import java.time.LocalDateTime;

public record HistoricoSolicitacaoResponse(
        StatusSolicitacao status,
        LocalDateTime data,
        String observacao
) {
}
