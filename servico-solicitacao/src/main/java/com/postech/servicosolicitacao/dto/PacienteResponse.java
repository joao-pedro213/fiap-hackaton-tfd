package com.postech.servicosolicitacao.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record PacienteResponse(
        UUID id,
        String cpf,
        String rg,
        String nome,
        LocalDate dataNascimento,
        String telefone,
        String email,
        String municipioResidencia,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
