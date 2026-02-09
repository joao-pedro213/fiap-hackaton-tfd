package com.postech.servicosolicitacao.exception;

public class PacienteJaCadastradoException extends RuntimeException {
    public PacienteJaCadastradoException(String cpf) {
        super("Paciente com CPF %s já cadastrado".formatted(cpf));
    }
}
