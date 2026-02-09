package com.postech.servicosolicitacao.service;

import com.postech.servicosolicitacao.dto.AlteracaoStatusSolicitacaoEvent;
import com.postech.servicosolicitacao.dto.AtualizarStatusRequest;
import com.postech.servicosolicitacao.dto.CriarSolicitacaoRequest;
import com.postech.servicosolicitacao.dto.HistoricoSolicitacaoResponse;
import com.postech.servicosolicitacao.dto.PacienteResponse;
import com.postech.servicosolicitacao.dto.SolicitacaoResponse;
import com.postech.servicosolicitacao.entity.HistoricoSolicitacao;
import com.postech.servicosolicitacao.entity.Paciente;
import com.postech.servicosolicitacao.entity.Solicitacao;
import com.postech.servicosolicitacao.entity.StatusSolicitacao;
import com.postech.servicosolicitacao.exception.PacienteNaoEncontradoException;
import com.postech.servicosolicitacao.exception.SolicitacaoNaoEncontradaException;
import com.postech.servicosolicitacao.mapper.SolicitacaoMapper;
import com.postech.servicosolicitacao.messaging.SolicitacaoMessageProducer;
import com.postech.servicosolicitacao.repository.HistoricoSolicitacaoRepository;
import com.postech.servicosolicitacao.repository.PacienteRepository;
import com.postech.servicosolicitacao.repository.SolicitacaoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitacaoServiceTest {
    @Mock
    private SolicitacaoRepository solicitacaoRepository;

    @Mock
    private HistoricoSolicitacaoRepository historicoRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private SolicitacaoMapper solicitacaoMapper;

    @Mock
    private SecurityService securityService;

    @Mock
    private SolicitacaoMessageProducer messageProducer;

    @InjectMocks
    private SolicitacaoService solicitacaoService;

    private final UUID pacienteId = UUID.randomUUID();
    private final UUID solicitacaoId = UUID.randomUUID();

    private Paciente createPaciente() {
        return Paciente.builder()
                .id(this.pacienteId)
                .cpf("123.456.789-00")
                .rg("MG-12.345.678")
                .nome("Maria Silva")
                .dataNascimento(LocalDate.of(1990, 5, 15))
                .telefone("(11) 99999-8888")
                .email("maria@email.com")
                .municipioResidencia("3106200")
                .build();
    }

    private Solicitacao createSolicitacao(Paciente paciente, StatusSolicitacao status) {
        return Solicitacao.builder()
                .id(this.solicitacaoId)
                .paciente(paciente)
                .justificativa("Necessita tratamento especializado")
                .criadoPorOperador(false)
                .status(status)
                .dataCriacao(LocalDateTime.now())
                .dataAtualizacao(LocalDateTime.now())
                .build();
    }

    private SolicitacaoResponse createResponse(Solicitacao solicitacao) {
        Paciente p = solicitacao.getPaciente();
        return new SolicitacaoResponse(
                solicitacao.getId(),
                new PacienteResponse(
                        p.getId(), p.getCpf(), p.getRg(), p.getNome(),
                        p.getDataNascimento(), p.getTelefone(), p.getEmail(),
                        p.getMunicipioResidencia(), null, null),
                solicitacao.getJustificativa(),
                solicitacao.isCriadoPorOperador(),
                solicitacao.getStatus(),
                solicitacao.getDataCriacao(),
                solicitacao.getDataAtualizacao());
    }

    @Test
    void shouldCreateSolicitacaoWithSuccess() {
        // Given
        Paciente paciente = createPaciente();
        CriarSolicitacaoRequest request = new CriarSolicitacaoRequest(this.pacienteId, "Necessita tratamento especializado");
        Solicitacao solicitacao = createSolicitacao(paciente, StatusSolicitacao.SUBMETIDA);
        HistoricoSolicitacao historico = HistoricoSolicitacao.builder()
                .solicitacao(solicitacao).status(StatusSolicitacao.SUBMETIDA).build();
        SolicitacaoResponse expectedResponse = createResponse(solicitacao);
        when(this.pacienteRepository.findById(this.pacienteId)).thenReturn(Optional.of(paciente));
        when(this.securityService.isOperador()).thenReturn(false);
        when(this.securityService.getTokenSub()).thenReturn("user-sub-123");
        when(this.solicitacaoMapper.toSolicitacao(eq(paciente), eq(request), eq(false))).thenReturn(solicitacao);
        when(this.solicitacaoRepository.save(any(Solicitacao.class))).thenReturn(solicitacao);
        when(this.solicitacaoMapper.toHistoricoSolicitacao(any(Solicitacao.class), eq("user-sub-123"))).thenReturn(historico);
        when(this.solicitacaoMapper.toAlteracaoStatusSolicitacaoEvent(eq(paciente), eq(historico)))
                .thenReturn(new AlteracaoStatusSolicitacaoEvent(solicitacao.getId(), paciente.getId(),
                        paciente.getNome(), paciente.getEmail(), paciente.getTelefone(),
                        StatusSolicitacao.SUBMETIDA, null));
        when(this.solicitacaoMapper.toResponse(any(Solicitacao.class))).thenReturn(expectedResponse);

        // When
        SolicitacaoResponse response = this.solicitacaoService.create(request);

        // Then
        assertThat(response).isEqualTo(expectedResponse);
        verify(this.pacienteRepository).findById(this.pacienteId);
        verify(this.solicitacaoRepository).save(any(Solicitacao.class));
        verify(this.historicoRepository).save(any(HistoricoSolicitacao.class));
        verify(this.messageProducer).sendMessage(any(AlteracaoStatusSolicitacaoEvent.class));
    }

    @Test
    void shouldThrowExceptionWhenPacienteNotFoundOnCreate() {
        // Given
        CriarSolicitacaoRequest request = new CriarSolicitacaoRequest(this.pacienteId, "Justificativa");
        when(this.pacienteRepository.findById(this.pacienteId)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> this.solicitacaoService.create(request))
                .isInstanceOf(PacienteNaoEncontradoException.class)
                .hasMessage("Paciente com ID %s não encontrado".formatted(this.pacienteId));
        verify(this.solicitacaoRepository, never()).save(any());
        verify(this.historicoRepository, never()).save(any());
    }

    @Test
    void shouldFindByIdWithSucess() {
        // Given
        Paciente paciente = createPaciente();
        Solicitacao solicitacao = createSolicitacao(paciente, StatusSolicitacao.SUBMETIDA);
        SolicitacaoResponse expectedResponse = createResponse(solicitacao);
        when(this.solicitacaoRepository.findById(this.solicitacaoId)).thenReturn(Optional.of(solicitacao));
        when(this.solicitacaoMapper.toResponse(solicitacao)).thenReturn(expectedResponse);

        // When
        SolicitacaoResponse response = this.solicitacaoService.findById(this.solicitacaoId);

        // Then
        assertThat(response).isEqualTo(expectedResponse);
        verify(this.solicitacaoRepository).findById(this.solicitacaoId);
    }

    @Test
    void shouldThrowExceptionWhenSolicitacaoNotFoundOnFindById() {
        // Given
        when(this.solicitacaoRepository.findById(this.solicitacaoId)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> this.solicitacaoService.findById(this.solicitacaoId))
                .isInstanceOf(SolicitacaoNaoEncontradaException.class)
                .hasMessage("Solicitação com ID %s não encontrada".formatted(this.solicitacaoId));
    }

    @Test
    void shouldFindAllHistoryWithSuccess() {
        // Given
        List<HistoricoSolicitacao> historicos = List.of(
                HistoricoSolicitacao.builder().status(StatusSolicitacao.SUBMETIDA).build(),
                HistoricoSolicitacao.builder().status(StatusSolicitacao.EM_ANALISE_MUNICIPAL).build());
        List<HistoricoSolicitacaoResponse> expectedResponse = List.of(
                new HistoricoSolicitacaoResponse(StatusSolicitacao.SUBMETIDA, LocalDateTime.now(), null),
                new HistoricoSolicitacaoResponse(StatusSolicitacao.EM_ANALISE_MUNICIPAL, LocalDateTime.now(), "Em análise"));
        when(this.solicitacaoRepository.existsById(this.solicitacaoId)).thenReturn(true);
        when(this.historicoRepository.findBySolicitacaoIdOrderByDataAsc(this.solicitacaoId)).thenReturn(historicos);
        when(this.solicitacaoMapper.toHistoricoResponseList(historicos)).thenReturn(expectedResponse);

        // When
        List<HistoricoSolicitacaoResponse> response = this.solicitacaoService.findAllHistory(this.solicitacaoId);

        // Then
        assertThat(response).isEqualTo(expectedResponse);
        assertThat(response).hasSize(2);
    }

    @Test
    void shouldThrowExceptionWhenSolicitacaoNotFoundOnFindAllHistory() {
        // Given
        when(this.solicitacaoRepository.existsById(this.solicitacaoId)).thenReturn(false);

        // When / Then
        assertThatThrownBy(() -> this.solicitacaoService.findAllHistory(this.solicitacaoId))
                .isInstanceOf(SolicitacaoNaoEncontradaException.class);

        verify(this.historicoRepository, never()).findBySolicitacaoIdOrderByDataAsc(any());
    }

    @Test
    void shouldFindAllWithStatusFilter() {
        // Given
        Paciente paciente = createPaciente();
        Solicitacao solicitacao = createSolicitacao(paciente, StatusSolicitacao.SUBMETIDA);
        Page<Solicitacao> pageSolicitacoes = new PageImpl<>(List.of(solicitacao), PageRequest.of(0, 10), 1);
        SolicitacaoResponse expectedResponse = createResponse(solicitacao);
        when(this.solicitacaoRepository.findByStatus(eq(StatusSolicitacao.SUBMETIDA), any(PageRequest.class)))
                .thenReturn(pageSolicitacoes);
        when(this.solicitacaoMapper.toResponse(solicitacao)).thenReturn(expectedResponse);

        // When
        Page<SolicitacaoResponse> response = this.solicitacaoService.findAll(StatusSolicitacao.SUBMETIDA, 0, 10);

        // Then
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().getFirst()).isEqualTo(expectedResponse);
        verify(this.solicitacaoRepository).findByStatus(eq(StatusSolicitacao.SUBMETIDA), any(PageRequest.class));
        verify(this.solicitacaoRepository, never()).findAll(any(PageRequest.class));
    }

    @Test
    void shouldFindAllWithoutStatusFilter() {
        // Given
        Paciente paciente = createPaciente();
        Solicitacao solicitacao = createSolicitacao(paciente, StatusSolicitacao.SUBMETIDA);
        Page<Solicitacao> pageSolicitacoes = new PageImpl<>(List.of(solicitacao), PageRequest.of(0, 10), 1);
        SolicitacaoResponse expectedResponse = createResponse(solicitacao);
        when(this.solicitacaoRepository.findAll(any(PageRequest.class))).thenReturn(pageSolicitacoes);
        when(this.solicitacaoMapper.toResponse(solicitacao)).thenReturn(expectedResponse);

        // When
        Page<SolicitacaoResponse> response = this.solicitacaoService.findAll(null, 0, 10);

        // Then
        assertThat(response.getContent()).hasSize(1);
        verify(this.solicitacaoRepository).findAll(any(PageRequest.class));
        verify(this.solicitacaoRepository, never()).findByStatus(any(), any());
    }

    @Test
    void shouldFindAllByCurrentUserWithoutStatusFilter() {
        // Given
        String cpf = "123.456.789-00";
        Paciente paciente = createPaciente();
        Solicitacao sol1 = createSolicitacao(paciente, StatusSolicitacao.SUBMETIDA);
        Solicitacao sol2 = sol1.toBuilder().id(UUID.randomUUID()).status(StatusSolicitacao.EM_ANALISE_MUNICIPAL).build();
        SolicitacaoResponse resp1 = createResponse(sol1);
        SolicitacaoResponse resp2 = createResponse(sol2);
        when(this.securityService.getPreferredUsername()).thenReturn(cpf);
        when(this.solicitacaoRepository.findByPacienteCpf(cpf)).thenReturn(List.of(sol1, sol2));
        when(this.solicitacaoMapper.toResponse(sol1)).thenReturn(resp1);
        when(this.solicitacaoMapper.toResponse(sol2)).thenReturn(resp2);

        // When
        List<SolicitacaoResponse> result = this.solicitacaoService.findAllByCurrentUser(null);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(resp1, resp2);
        verify(this.solicitacaoRepository).findByPacienteCpf(cpf);
        verify(this.solicitacaoRepository, never()).findByPacienteCpfAndStatus(any(), any());
    }

    @Test
    void shouldFindAllByCurrentUserWithStatusFilter() {
        // Given
        String cpf = "123.456.789-00";
        Paciente paciente = createPaciente();
        Solicitacao solicitacao = createSolicitacao(paciente, StatusSolicitacao.SUBMETIDA);
        SolicitacaoResponse expectedResponse = createResponse(solicitacao);
        when(this.securityService.getPreferredUsername()).thenReturn(cpf);
        when(this.solicitacaoRepository.findByPacienteCpfAndStatus(cpf, StatusSolicitacao.SUBMETIDA))
                .thenReturn(List.of(solicitacao));
        when(this.solicitacaoMapper.toResponse(solicitacao)).thenReturn(expectedResponse);

        // When
        List<SolicitacaoResponse> result = this.solicitacaoService.findAllByCurrentUser(StatusSolicitacao.SUBMETIDA);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.getFirst()).isEqualTo(expectedResponse);
        verify(this.solicitacaoRepository).findByPacienteCpfAndStatus(cpf, StatusSolicitacao.SUBMETIDA);
        verify(this.solicitacaoRepository, never()).findByPacienteCpf(any());
    }

    @Test
    void shouldUpdateStatusWithSuccess() {
        // Given
        Paciente paciente = createPaciente();
        Solicitacao solicitacao = createSolicitacao(paciente, StatusSolicitacao.SUBMETIDA);
        AtualizarStatusRequest request = new AtualizarStatusRequest(StatusSolicitacao.EM_ANALISE_MUNICIPAL, "Encaminhada para análise");
        Solicitacao atualizada = solicitacao.toBuilder().status(StatusSolicitacao.EM_ANALISE_MUNICIPAL).build();
        HistoricoSolicitacao historico = HistoricoSolicitacao.builder()
                .solicitacao(atualizada).status(StatusSolicitacao.EM_ANALISE_MUNICIPAL)
                .observacao("Encaminhada para análise").build();
        SolicitacaoResponse expectedResponse = createResponse(atualizada);
        when(this.solicitacaoRepository.findById(this.solicitacaoId)).thenReturn(Optional.of(solicitacao));
        when(this.solicitacaoRepository.save(any(Solicitacao.class))).thenReturn(atualizada);
        when(this.securityService.getTokenSub()).thenReturn("user-sub-456");
        when(this.solicitacaoMapper.toHistoricoSolicitacao(eq(atualizada), eq(request), eq("user-sub-456")))
                .thenReturn(historico);
        when(this.solicitacaoMapper.toAlteracaoStatusSolicitacaoEvent(eq(paciente), eq(historico)))
                .thenReturn(new AlteracaoStatusSolicitacaoEvent(solicitacao.getId(), paciente.getId(),
                        paciente.getNome(), paciente.getEmail(), paciente.getTelefone(),
                        StatusSolicitacao.EM_ANALISE_MUNICIPAL, "Encaminhada para análise"));
        when(this.solicitacaoMapper.toResponse(atualizada)).thenReturn(expectedResponse);

        // When
        SolicitacaoResponse response = this.solicitacaoService.updateStatus(this.solicitacaoId, request);

        // Then
        assertThat(response).isEqualTo(expectedResponse);
        assertThat(response.status()).isEqualTo(StatusSolicitacao.EM_ANALISE_MUNICIPAL);
        verify(this.solicitacaoRepository).save(any(Solicitacao.class));
        verify(this.historicoRepository).save(any(HistoricoSolicitacao.class));
        verify(this.messageProducer).sendMessage(any(AlteracaoStatusSolicitacaoEvent.class));
    }

    @Test
    void shouldThrowExceptionWhenSolicitacaoNotFoundOnUpdateStatus() {
        // Given
        AtualizarStatusRequest request = new AtualizarStatusRequest(StatusSolicitacao.EM_ANALISE_MUNICIPAL, "Observação");
        when(this.solicitacaoRepository.findById(this.solicitacaoId)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> this.solicitacaoService.updateStatus(this.solicitacaoId, request))
                .isInstanceOf(SolicitacaoNaoEncontradaException.class);

        verify(this.solicitacaoRepository, never()).save(any());
        verify(this.historicoRepository, never()).save(any());
    }
}
