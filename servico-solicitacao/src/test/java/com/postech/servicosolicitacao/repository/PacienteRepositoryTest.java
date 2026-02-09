package com.postech.servicosolicitacao.repository;

import com.postech.servicosolicitacao.api.config.AuditConfig;
import com.postech.servicosolicitacao.entity.Paciente;
import com.postech.servicosolicitacao.service.SecurityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(AuditConfig.class)
@Sql(value = {"/infrastructure/paciente/repository/paciente-test-sample.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
class PacienteRepositoryTest {
    @Autowired
    private PacienteRepository repository;

    @MockitoBean
    private SecurityService securityService;

    @Test
    void shouldFindPacienteByCpf() {
        // Given
        String cpf = "123.456.789-00";

        // When
        Optional<Paciente> found = this.repository.findByCpf(cpf);

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getCpf()).isEqualTo(cpf);
        assertThat(found.get().getNome()).isEqualTo("Maria Silva");
    }

    @Test
    void shouldReturnEmptyWhenCpfNotFound() {
        // Given
        String cpf = "000.000.000-00";

        // When
        Optional<Paciente> found = this.repository.findByCpf(cpf);

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void shouldFindPacienteById() {
        // Given
        String cpf = "987.654.321-00";

        // When
        Optional<Paciente> paciente = this.repository.findByCpf(cpf);

        // Then
        assertThat(paciente).isPresent();
        assertThat(paciente.get().getId()).isNotNull();
        assertThat(paciente.get().getNome()).isEqualTo("João Santos");
        assertThat(paciente.get().getRg()).isEqualTo("SP-98.765.432");
        assertThat(paciente.get().getMunicipioResidencia()).isEqualTo("3550308");
    }

    @Test
    void shouldSavePacienteWithAuditFields() {
        // Given
        String expectedSub = "user-sub-test";
        when(this.securityService.getTokenSub()).thenReturn(expectedSub);
        Paciente paciente = Paciente
                .builder()
                .cpf("111.222.333-44")
                .rg("RJ-11.222.333")
                .nome("Ana Oliveira")
                .dataNascimento(LocalDate.of(1995, 3, 10))
                .telefone("(31) 97777-6666")
                .email("ana@email.com")
                .municipioResidencia("3304557")
                .build();

        // When
        Paciente saved = this.repository.save(paciente);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCpf()).isEqualTo("111.222.333-44");
        assertThat(saved.getNome()).isEqualTo("Ana Oliveira");
        assertThat(saved.getDataCriacao()).isNotNull();
        assertThat(saved.getCriadoPor()).isEqualTo(expectedSub);
        assertThat(saved.getDataAtualizacao()).isNotNull();
        assertThat(saved.getAtualizadoPor()).isEqualTo(expectedSub);
    }
}
