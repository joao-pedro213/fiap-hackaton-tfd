package com.postech.servicosolicitacao.mapper;

import com.postech.servicosolicitacao.dto.CriarPacienteRequest;
import com.postech.servicosolicitacao.dto.PacienteResponse;
import com.postech.servicosolicitacao.entity.Paciente;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PacienteMapperTest {
    private final PacienteMapper mapper = new PacienteMapperImpl();

    @Test
    void shouldMapRequestToEntity() {
        // Given
        CriarPacienteRequest request = new CriarPacienteRequest(
                "123.456.789-00",
                "MG-12.345.678",
                "Maria Silva",
                LocalDate.of(1990, 5, 15),
                "(11) 99999-8888",
                "maria@email.com",
                "3106200");

        // When
        Paciente entity = this.mapper.toEntity(request);

        // Then
        assertThat(entity.getId()).isNull();
        assertThat(entity.getCpf()).isEqualTo("123.456.789-00");
        assertThat(entity.getRg()).isEqualTo("MG-12.345.678");
        assertThat(entity.getNome()).isEqualTo("Maria Silva");
        assertThat(entity.getDataNascimento()).isEqualTo(LocalDate.of(1990, 5, 15));
        assertThat(entity.getTelefone()).isEqualTo("(11) 99999-8888");
        assertThat(entity.getEmail()).isEqualTo("maria@email.com");
        assertThat(entity.getMunicipioResidencia()).isEqualTo("3106200");
        assertThat(entity.getDataCriacao()).isNull();
        assertThat(entity.getCriadoPor()).isNull();
        assertThat(entity.getDataAtualizacao()).isNull();
        assertThat(entity.getAtualizadoPor()).isNull();
    }

    @Test
    void shouldReturnNullEntityWhenRequestIsNull() {
        // When
        Paciente entity = this.mapper.toEntity(null);

        // Then
        assertThat(entity).isNull();
    }

    @Test
    void shouldMapEntityToResponse() {
        // Given
        UUID id = UUID.randomUUID();
        LocalDateTime dataCriacao = LocalDateTime.of(2026, 1, 10, 9, 0);
        LocalDateTime dataAtualizacao = LocalDateTime.of(2026, 1, 11, 14, 0);
        Paciente paciente = Paciente.builder()
                .id(id)
                .cpf("123.456.789-00")
                .rg("MG-12.345.678")
                .nome("Maria Silva")
                .dataNascimento(LocalDate.of(1990, 5, 15))
                .telefone("(11) 99999-8888")
                .email("maria@email.com")
                .municipioResidencia("3106200")
                .dataCriacao(dataCriacao)
                .dataAtualizacao(dataAtualizacao)
                .criadoPor("user-sub-123")
                .atualizadoPor("user-sub-123")
                .build();

        // When
        PacienteResponse response = this.mapper.toResponse(paciente);

        // Then
        assertThat(response.id()).isEqualTo(id);
        assertThat(response.cpf()).isEqualTo("123.456.789-00");
        assertThat(response.rg()).isEqualTo("MG-12.345.678");
        assertThat(response.nome()).isEqualTo("Maria Silva");
        assertThat(response.dataNascimento()).isEqualTo(LocalDate.of(1990, 5, 15));
        assertThat(response.telefone()).isEqualTo("(11) 99999-8888");
        assertThat(response.email()).isEqualTo("maria@email.com");
        assertThat(response.municipioResidencia()).isEqualTo("3106200");
        assertThat(response.dataCriacao()).isEqualTo(dataCriacao);
        assertThat(response.dataAtualizacao()).isEqualTo(dataAtualizacao);
    }

    @Test
    void shouldReturnNullResponseWhenEntityIsNull() {
        // When
        PacienteResponse response = this.mapper.toResponse(null);

        // Then
        assertThat(response).isNull();
    }
}
