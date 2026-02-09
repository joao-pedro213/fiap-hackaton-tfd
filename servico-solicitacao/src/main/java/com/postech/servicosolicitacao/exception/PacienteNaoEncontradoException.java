package com.postech.servicosolicitacao.exception;

import java.util.UUID;

public class PacienteNaoEncontradoException extends RecursoNaoEncontradoException {

    public PacienteNaoEncontradoException(UUID id) {
        super("Paciente com ID %s não encontrado".formatted(id));
    }
}
