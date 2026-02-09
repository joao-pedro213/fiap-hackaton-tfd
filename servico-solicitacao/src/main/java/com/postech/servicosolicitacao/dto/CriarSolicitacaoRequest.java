package com.postech.servicosolicitacao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CriarSolicitacaoRequest(
        @NotNull UUID pacienteId,
        @NotBlank String justificativa
) {
}
