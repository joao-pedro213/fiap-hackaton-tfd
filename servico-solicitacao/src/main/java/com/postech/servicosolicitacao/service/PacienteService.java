package com.postech.servicosolicitacao.service;

import com.postech.servicosolicitacao.dto.CriarPacienteRequest;
import com.postech.servicosolicitacao.dto.PacienteResponse;
import com.postech.servicosolicitacao.entity.Paciente;
import com.postech.servicosolicitacao.exception.PacienteJaCadastradoException;
import com.postech.servicosolicitacao.mapper.PacienteMapper;
import com.postech.servicosolicitacao.repository.PacienteRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class PacienteService {
    private final PacienteRepository pacienteRepository;
    private final PacienteMapper pacienteMapper;

    @Transactional
    public PacienteResponse create(CriarPacienteRequest request) {
        if (this.pacienteRepository.findByCpf(request.cpf()).isPresent()) {
            throw new PacienteJaCadastradoException(request.cpf());
        }
        Paciente paciente = this.pacienteMapper.toEntity(request);
        paciente = this.pacienteRepository.save(paciente);
        return pacienteMapper.toResponse(paciente);
    }
}
