package com.postech.servicosolicitacao.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record CriarPacienteRequest(
        @NotBlank @Pattern(regexp = "\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}") String cpf,
        @NotBlank String rg,
        @NotBlank String nome,
        @NotNull LocalDate dataNascimento,
        @NotBlank @Pattern(regexp = "\\(\\d{2}\\) \\d{4,5}-\\d{4}") String telefone,
        @Email String email,
        @NotBlank @Pattern(regexp = "\\d{1,7}") String municipioResidencia
) {
}
