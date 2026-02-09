package com.postech.servicosolicitacao.exception;

import java.util.UUID;

public class SolicitacaoNaoEncontradaException extends RecursoNaoEncontradoException {

    public SolicitacaoNaoEncontradaException(UUID id) {
        super("Solicitação com ID %s não encontrada".formatted(id));
    }
}
