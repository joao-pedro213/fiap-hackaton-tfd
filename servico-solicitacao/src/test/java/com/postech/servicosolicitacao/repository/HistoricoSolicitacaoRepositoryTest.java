package com.postech.servicosolicitacao.repository;

import com.postech.servicosolicitacao.api.config.AuditConfig;
import com.postech.servicosolicitacao.entity.HistoricoSolicitacao;
import com.postech.servicosolicitacao.entity.Solicitacao;
import com.postech.servicosolicitacao.entity.StatusSolicitacao;
import com.postech.servicosolicitacao.service.SecurityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(AuditConfig.class)
@Sql(value = {"/infrastructure/historico/repository/historico-test-sample.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
class HistoricoSolicitacaoRepositoryTest {
    @Autowired
    private HistoricoSolicitacaoRepository repository;

    @Autowired
    private SolicitacaoRepository solicitacaoRepository;

    @MockitoBean
    private SecurityService securityService;

    @Test
    void shouldFindBySolicitacaoIdOrderByDataAsc() {
        // Given
        UUID solicitacaoId = UUID.fromString("c3d4e5f6-a7b8-9012-cdef-234567890abc");

        // When
        List<HistoricoSolicitacao> historicos = this.repository
                .findBySolicitacaoIdOrderByDataAsc(solicitacaoId);

        // Then
        assertThat(historicos).hasSize(2);
        assertThat(historicos.get(0).getStatus()).isEqualTo(StatusSolicitacao.SUBMETIDA);
        assertThat(historicos.get(0).getObservacao()).isEqualTo("Solicitação criada");
        assertThat(historicos.get(1).getStatus()).isEqualTo(StatusSolicitacao.EM_ANALISE_MUNICIPAL);
        assertThat(historicos.get(1).getObservacao()).isEqualTo("Encaminhada para análise");
        assertThat(historicos.get(0).getData()).isBefore(historicos.get(1).getData());
    }

    @Test
    void shouldReturnEmptyListWhenNoHistoricoForSolicitacao() {
        // Given
        UUID solicitacaoId = UUID.randomUUID();

        // When
        List<HistoricoSolicitacao> historicos = this.repository
                .findBySolicitacaoIdOrderByDataAsc(solicitacaoId);

        // Then
        assertThat(historicos).isEmpty();
    }

    @Test
    void shouldReturnOnlyHistoricosForGivenSolicitacao() {
        // Given
        UUID solicitacaoId = UUID.fromString("d4e5f6a7-b8c9-0123-defa-345678901bcd");

        // When
        List<HistoricoSolicitacao> historicos = this.repository
                .findBySolicitacaoIdOrderByDataAsc(solicitacaoId);

        // Then
        assertThat(historicos).hasSize(1);
        assertThat(historicos.get(0).getStatus()).isEqualTo(StatusSolicitacao.SUBMETIDA);
        assertThat(historicos.get(0).getObservacao()).isEqualTo("Solicitação criada pelo operador");
    }

    @Test
    void shouldSaveHistoricoSolicitacao() {
        // Given
        Solicitacao solicitacao = this.solicitacaoRepository
                .findById(UUID.fromString("c3d4e5f6-a7b8-9012-cdef-234567890abc"))
                .orElseThrow();
        HistoricoSolicitacao historico = HistoricoSolicitacao
                .builder()
                .solicitacao(solicitacao)
                .usuarioSub("user-sub-test")
                .status(StatusSolicitacao.APROVADA_MUNICIPIO)
                .observacao("Aprovada pelo município")
                .build();

        // When
        HistoricoSolicitacao saved = this.repository.save(historico);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getSolicitacao().getId()).isEqualTo(solicitacao.getId());
        assertThat(saved.getUsuarioSub()).isEqualTo("user-sub-test");
        assertThat(saved.getStatus()).isEqualTo(StatusSolicitacao.APROVADA_MUNICIPIO);
        assertThat(saved.getObservacao()).isEqualTo("Aprovada pelo município");
    }
}
