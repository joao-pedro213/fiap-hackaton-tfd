package com.postech.servicosolicitacao.dto;

import com.postech.servicosolicitacao.entity.StatusSolicitacao;

import java.util.UUID;

public record AlteracaoStatusSolicitacaoEvent(
        UUID idSolicitacao,
        UUID idPaciente,
        String nomePaciente,
        String emailPaciente,
        String telefonePaciente,
        StatusSolicitacao status,
        String observacao
) {
}
