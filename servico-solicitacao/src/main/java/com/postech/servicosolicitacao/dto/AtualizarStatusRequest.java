package com.postech.servicosolicitacao.dto;

import com.postech.servicosolicitacao.entity.StatusSolicitacao;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusRequest(
        @NotNull StatusSolicitacao novoStatus,
        String observacao
) {
}
