package com.postech.servicosolicitacao.repository;

import com.postech.servicosolicitacao.api.config.AuditConfig;
import com.postech.servicosolicitacao.entity.Paciente;
import com.postech.servicosolicitacao.entity.Solicitacao;
import com.postech.servicosolicitacao.entity.StatusSolicitacao;
import com.postech.servicosolicitacao.service.SecurityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(AuditConfig.class)
@Sql(value = {"/infrastructure/solicitacao/repository/solicitacao-test-sample.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
class SolicitacaoRepositoryTest {
    @Autowired
    private SolicitacaoRepository repository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @MockitoBean
    private SecurityService securityService;

    @Test
    void shouldFindSolicitacaoById() {
        // Given
        UUID id = UUID.fromString("c3d4e5f6-a7b8-9012-cdef-234567890abc");

        // When
        Optional<Solicitacao> found = this.repository.findById(id);

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getJustificativa()).isEqualTo("Necessita tratamento especializado");
        assertThat(found.get().getStatus()).isEqualTo(StatusSolicitacao.SUBMETIDA);
        assertThat(found.get().isCriadoPorOperador()).isFalse();
    }

    @Test
    void shouldReturnEmptyWhenIdNotFound() {
        // Given
        UUID id = UUID.randomUUID();

        // When
        Optional<Solicitacao> found = this.repository.findById(id);

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void shouldFindByStatus() {
        // When
        Page<Solicitacao> submetidas = this.repository
                .findByStatus(StatusSolicitacao.SUBMETIDA, PageRequest.of(0, 10));

        // Then
        assertThat(submetidas.getContent()).hasSize(3);
        assertThat(submetidas.getContent()).allMatch(s -> s.getStatus() == StatusSolicitacao.SUBMETIDA);
    }

    @Test
    void shouldFindByStatusWithPagination() {
        // When
        Page<Solicitacao> page = this.repository
                .findByStatus(StatusSolicitacao.SUBMETIDA, PageRequest.of(0, 1));

        // Then
        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getTotalPages()).isEqualTo(3);
    }

    @Test
    void shouldReturnEmptyPageWhenNoSolicitacaoWithStatus() {
        // When
        Page<Solicitacao> page = this.repository
                .findByStatus(StatusSolicitacao.APROVADA, PageRequest.of(0, 10));

        // Then
        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isZero();
    }

    @Test
    void shouldFindByPacienteCpf() {
        // When
        List<Solicitacao> result = this.repository.findByPacienteCpf("123.456.789-00");

        // Then
        assertThat(result).hasSize(3);
        assertThat(result).allMatch(s -> s.getPaciente().getCpf().equals("123.456.789-00"));
    }

    @Test
    void shouldFindByPacienteCpfAndStatus() {
        // When
        List<Solicitacao> result = this.repository
                .findByPacienteCpfAndStatus("123.456.789-00", StatusSolicitacao.SUBMETIDA);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(s -> s.getStatus() == StatusSolicitacao.SUBMETIDA);
        assertThat(result).allMatch(s -> s.getPaciente().getCpf().equals("123.456.789-00"));
    }

    @Test
    void shouldReturnEmptyListWhenCpfNotFound() {
        // When
        List<Solicitacao> result = this.repository.findByPacienteCpf("000.000.000-00");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldSaveSolicitacaoWithAuditFields() {
        // Given
        String expectedSub = "user-sub-test";
        when(this.securityService.getTokenSub()).thenReturn(expectedSub);
        Paciente paciente = this.pacienteRepository
                .findById(UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890"))
                .orElseThrow();
        Solicitacao solicitacao = Solicitacao
                .builder()
                .paciente(paciente)
                .justificativa("Nova solicitação de teste")
                .criadoPorOperador(true)
                .status(StatusSolicitacao.SUBMETIDA)
                .build();

        // When
        Solicitacao saved = this.repository.save(solicitacao);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getPaciente().getId()).isEqualTo(paciente.getId());
        assertThat(saved.getJustificativa()).isEqualTo("Nova solicitação de teste");
        assertThat(saved.isCriadoPorOperador()).isTrue();
        assertThat(saved.getStatus()).isEqualTo(StatusSolicitacao.SUBMETIDA);
        assertThat(saved.getDataCriacao()).isNotNull();
        assertThat(saved.getCriadoPor()).isEqualTo(expectedSub);
        assertThat(saved.getDataAtualizacao()).isNotNull();
        assertThat(saved.getAtualizadoPor()).isEqualTo(expectedSub);
    }
}
