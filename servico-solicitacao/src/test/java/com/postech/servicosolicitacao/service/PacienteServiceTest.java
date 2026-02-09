package com.postech.servicosolicitacao.service;

import com.postech.servicosolicitacao.dto.CriarPacienteRequest;
import com.postech.servicosolicitacao.dto.PacienteResponse;
import com.postech.servicosolicitacao.entity.Paciente;
import com.postech.servicosolicitacao.exception.PacienteJaCadastradoException;
import com.postech.servicosolicitacao.mapper.PacienteMapper;
import com.postech.servicosolicitacao.repository.PacienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {
    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private PacienteMapper pacienteMapper;

    @InjectMocks
    private PacienteService pacienteService;

    @Test
    void shouldCreatePacienteWithSuccess() {
        // Given
        CriarPacienteRequest request = new CriarPacienteRequest(
                "123.456.789-00",
                "MG-12.345.678",
                "Maria Silva",
                LocalDate.of(1990, 5, 15),
                "(11) 99999-8888",
                "maria@email.com",
                "3106200");
        Paciente entity = Paciente
                .builder()
                .cpf(request.cpf())
                .rg(request.rg())
                .nome(request.nome())
                .dataNascimento(request.dataNascimento())
                .telefone(request.telefone())
                .email(request.email())
                .municipioResidencia(request.municipioResidencia())
                .build();
        Paciente saved = entity
                .toBuilder()
                .id(UUID.randomUUID())
                .dataCriacao(LocalDateTime.now())
                .dataAtualizacao(LocalDateTime.now())
                .criadoPor("user-sub")
                .atualizadoPor("user-sub")
                .build();
        PacienteResponse expectedResponse = new PacienteResponse(
                saved.getId(),
                saved.getCpf(),
                saved.getRg(),
                saved.getNome(),
                saved.getDataNascimento(),
                saved.getTelefone(),
                saved.getEmail(),
                saved.getMunicipioResidencia(),
                saved.getDataCriacao(),
                saved.getDataAtualizacao());
        when(this.pacienteRepository.findByCpf(request.cpf())).thenReturn(Optional.empty());
        when(this.pacienteMapper.toEntity(request)).thenReturn(entity);
        when(this.pacienteRepository.save(entity)).thenReturn(saved);
        when(this.pacienteMapper.toResponse(saved)).thenReturn(expectedResponse);

        // When
        PacienteResponse response = this.pacienteService.create(request);

        // Then
        assertThat(response).isEqualTo(expectedResponse);
        verify(this.pacienteRepository).findByCpf(request.cpf());
        verify(this.pacienteMapper).toEntity(request);
        verify(this.pacienteRepository).save(entity);
        verify(this.pacienteMapper).toResponse(saved);
    }

    @Test
    void shouldThrowExceptionWhenCpfConflict() {
        // Given
        String cpf = "123.456.789-00";
        CriarPacienteRequest request = new CriarPacienteRequest(
                cpf,
                "MG-12.345.678",
                "Maria Silva",
                LocalDate.of(1990, 5, 15),
                "(11) 99999-8888",
                "maria@email.com",
                "3106200"
        );
        Paciente existente = Paciente.builder().cpf(cpf).build();
        when(this.pacienteRepository.findByCpf(cpf)).thenReturn(Optional.of(existente));

        // When / Then
        assertThatThrownBy(() -> this.pacienteService.create(request))
                .isInstanceOf(PacienteJaCadastradoException.class)
                .hasMessage("Paciente com CPF %s já cadastrado".formatted(cpf));
        verify(this.pacienteRepository).findByCpf(cpf);
        verify(this.pacienteRepository, never()).save(any());
        verify(this.pacienteMapper, never()).toEntity(any());
    }
}
