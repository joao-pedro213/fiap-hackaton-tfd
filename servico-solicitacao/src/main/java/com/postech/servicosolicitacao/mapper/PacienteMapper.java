package com.postech.servicosolicitacao.mapper;

import com.postech.servicosolicitacao.dto.CriarPacienteRequest;
import com.postech.servicosolicitacao.dto.PacienteResponse;
import com.postech.servicosolicitacao.entity.Paciente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PacienteMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "criadoPor", ignore = true)
    @Mapping(target = "dataAtualizacao", ignore = true)
    @Mapping(target = "atualizadoPor", ignore = true)
    Paciente toEntity(CriarPacienteRequest request);

    PacienteResponse toResponse(Paciente paciente);
}
