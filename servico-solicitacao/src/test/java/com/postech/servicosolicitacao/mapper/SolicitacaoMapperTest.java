package com.postech.servicosolicitacao.mapper;

import com.postech.servicosolicitacao.dto.AlteracaoStatusSolicitacaoEvent;
import com.postech.servicosolicitacao.dto.AtualizarStatusRequest;
import com.postech.servicosolicitacao.dto.CriarSolicitacaoRequest;
import com.postech.servicosolicitacao.dto.HistoricoSolicitacaoResponse;
import com.postech.servicosolicitacao.dto.SolicitacaoResponse;
import com.postech.servicosolicitacao.entity.HistoricoSolicitacao;
import com.postech.servicosolicitacao.entity.Paciente;
import com.postech.servicosolicitacao.entity.Solicitacao;
import com.postech.servicosolicitacao.entity.StatusSolicitacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SolicitacaoMapperTest {
    private SolicitacaoMapper mapper;

    @BeforeEach
    void setUp() {
        SolicitacaoMapperImpl impl = new SolicitacaoMapperImpl();
        try {
            Field field = SolicitacaoMapperImpl.class.getDeclaredField("pacienteMapper");
            field.setAccessible(true);
            field.set(impl, new PacienteMapperImpl());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.mapper = impl;
    }

    private Paciente createPaciente() {
        return Paciente.builder()
                .id(UUID.randomUUID())
                .cpf("123.456.789-00")
                .rg("MG-12.345.678")
                .nome("Maria Silva")
                .dataNascimento(LocalDate.of(1990, 5, 15))
                .telefone("(11) 99999-8888")
                .email("maria@email.com")
                .municipioResidencia("3106200")
                .dataCriacao(LocalDateTime.of(2026, 1, 10, 9, 0))
                .dataAtualizacao(LocalDateTime.of(2026, 1, 10, 9, 0))
                .build();
    }

    @Test
    void shouldMapSolicitacaoToResponse() {
        // Given
        Paciente paciente = createPaciente();
        Solicitacao solicitacao = Solicitacao.builder()
                .id(UUID.randomUUID())
                .paciente(paciente)
                .justificativa("Necessita tratamento especializado")
                .criadoPorOperador(false)
                .status(StatusSolicitacao.SUBMETIDA)
                .dataCriacao(LocalDateTime.of(2026, 1, 10, 9, 0))
                .dataAtualizacao(LocalDateTime.of(2026, 1, 11, 14, 0))
                .build();

        // When
        SolicitacaoResponse response = this.mapper.toResponse(solicitacao);

        // Then
        assertThat(response.id()).isEqualTo(solicitacao.getId());
        assertThat(response.paciente()).isNotNull();
        assertThat(response.paciente().cpf()).isEqualTo("123.456.789-00");
        assertThat(response.paciente().nome()).isEqualTo("Maria Silva");
        assertThat(response.justificativa()).isEqualTo("Necessita tratamento especializado");
        assertThat(response.criadoPorOperador()).isFalse();
        assertThat(response.status()).isEqualTo(StatusSolicitacao.SUBMETIDA);
        assertThat(response.dataCriacao()).isEqualTo(LocalDateTime.of(2026, 1, 10, 9, 0));
        assertThat(response.dataAtualizacao()).isEqualTo(LocalDateTime.of(2026, 1, 11, 14, 0));
    }

    @Test
    void shouldReturnNullResponseWhenSolicitacaoIsNull() {
        // When
        SolicitacaoResponse response = this.mapper.toResponse(null);

        // Then
        assertThat(response).isNull();
    }

    @Test
    void shouldMapHistoricoToResponse() {
        // Given
        HistoricoSolicitacao historico = HistoricoSolicitacao.builder()
                .id(UUID.randomUUID())
                .status(StatusSolicitacao.EM_ANALISE_MUNICIPAL)
                .data(LocalDateTime.of(2026, 1, 11, 10, 0))
                .observacao("Encaminhada para análise")
                .build();

        // When
        HistoricoSolicitacaoResponse response = this.mapper.toHistoricoResponse(historico);

        // Then
        assertThat(response.status()).isEqualTo(StatusSolicitacao.EM_ANALISE_MUNICIPAL);
        assertThat(response.data()).isEqualTo(LocalDateTime.of(2026, 1, 11, 10, 0));
        assertThat(response.observacao()).isEqualTo("Encaminhada para análise");
    }

    @Test
    void shouldReturnNullHistoricoResponseWhenHistoricoIsNull() {
        // When
        HistoricoSolicitacaoResponse response = this.mapper.toHistoricoResponse(null);

        // Then
        assertThat(response).isNull();
    }

    @Test
    void shouldMapHistoricoListToResponseList() {
        // Given
        List<HistoricoSolicitacao> historicos = List.of(
                HistoricoSolicitacao.builder()
                        .status(StatusSolicitacao.SUBMETIDA)
                        .data(LocalDateTime.of(2026, 1, 10, 9, 0))
                        .observacao("Solicitação criada")
                        .build(),
                HistoricoSolicitacao.builder()
                        .status(StatusSolicitacao.EM_ANALISE_MUNICIPAL)
                        .data(LocalDateTime.of(2026, 1, 11, 10, 0))
                        .observacao("Encaminhada para análise")
                        .build());

        // When
        List<HistoricoSolicitacaoResponse> responses = this.mapper.toHistoricoResponseList(historicos);

        // Then
        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).status()).isEqualTo(StatusSolicitacao.SUBMETIDA);
        assertThat(responses.get(0).observacao()).isEqualTo("Solicitação criada");
        assertThat(responses.get(1).status()).isEqualTo(StatusSolicitacao.EM_ANALISE_MUNICIPAL);
        assertThat(responses.get(1).observacao()).isEqualTo("Encaminhada para análise");
    }

    @Test
    void shouldReturnNullListWhenHistoricoListIsNull() {
        // When
        List<HistoricoSolicitacaoResponse> responses = this.mapper.toHistoricoResponseList(null);

        // Then
        assertThat(responses).isNull();
    }

    @Test
    void shouldMapToSolicitacao() {
        // Given
        Paciente paciente = createPaciente();
        CriarSolicitacaoRequest request = new CriarSolicitacaoRequest(paciente.getId(), "Necessita tratamento");

        // When
        Solicitacao solicitacao = this.mapper.toSolicitacao(paciente, request, true);

        // Then
        assertThat(solicitacao.getId()).isNull();
        assertThat(solicitacao.getPaciente()).isEqualTo(paciente);
        assertThat(solicitacao.getJustificativa()).isEqualTo("Necessita tratamento");
        assertThat(solicitacao.isCriadoPorOperador()).isTrue();
        assertThat(solicitacao.getStatus()).isEqualTo(StatusSolicitacao.SUBMETIDA);
    }

    @Test
    void shouldMapToHistoricoSolicitacaoOnCreation() {
        // Given
        Solicitacao solicitacao = Solicitacao.builder()
                .id(UUID.randomUUID())
                .status(StatusSolicitacao.SUBMETIDA)
                .build();
        String usuarioSub = "user-123";

        // When
        HistoricoSolicitacao historico = this.mapper.toHistoricoSolicitacao(solicitacao, usuarioSub);

        // Then
        assertThat(historico.getId()).isNull();
        assertThat(historico.getSolicitacao()).isEqualTo(solicitacao);
        assertThat(historico.getUsuarioSub()).isEqualTo("user-123");
        assertThat(historico.getStatus()).isEqualTo(StatusSolicitacao.SUBMETIDA);
        assertThat(historico.getObservacao()).isNull();
        assertThat(historico.getData()).isNotNull();
    }

    @Test
    void shouldMapToHistoricoSolicitacaoOnStatusUpdate() {
        // Given
        Solicitacao solicitacao = Solicitacao.builder()
                .id(UUID.randomUUID())
                .status(StatusSolicitacao.EM_ANALISE_MUNICIPAL)
                .build();
        AtualizarStatusRequest request = new AtualizarStatusRequest(
                StatusSolicitacao.EM_ANALISE_MUNICIPAL, "Encaminhada para análise");
        String usuarioSub = "operador-456";

        // When
        HistoricoSolicitacao historico = this.mapper.toHistoricoSolicitacao(solicitacao, request, usuarioSub);

        // Then
        assertThat(historico.getId()).isNull();
        assertThat(historico.getSolicitacao()).isEqualTo(solicitacao);
        assertThat(historico.getUsuarioSub()).isEqualTo("operador-456");
        assertThat(historico.getStatus()).isEqualTo(StatusSolicitacao.EM_ANALISE_MUNICIPAL);
        assertThat(historico.getObservacao()).isEqualTo("Encaminhada para análise");
        assertThat(historico.getData()).isNotNull();
    }

    @Test
    void shouldMapToAlteracaoStatusSolicitacaoEvent() {
        // Given
        Paciente paciente = createPaciente();
        Solicitacao solicitacao = Solicitacao.builder()
                .id(UUID.randomUUID())
                .paciente(paciente)
                .build();
        HistoricoSolicitacao historico = HistoricoSolicitacao.builder()
                .solicitacao(solicitacao)
                .status(StatusSolicitacao.APROVADA_MUNICIPIO)
                .observacao("Aprovada pelo município")
                .build();

        // When
        AlteracaoStatusSolicitacaoEvent event = this.mapper.toAlteracaoStatusSolicitacaoEvent(paciente, historico);

        // Then
        assertThat(event.idSolicitacao()).isEqualTo(solicitacao.getId());
        assertThat(event.idPaciente()).isEqualTo(paciente.getId());
        assertThat(event.nomePaciente()).isEqualTo("Maria Silva");
        assertThat(event.emailPaciente()).isEqualTo("maria@email.com");
        assertThat(event.telefonePaciente()).isEqualTo("(11) 99999-8888");
        assertThat(event.status()).isEqualTo(StatusSolicitacao.APROVADA_MUNICIPIO);
        assertThat(event.observacao()).isEqualTo("Aprovada pelo município");
    }
}
