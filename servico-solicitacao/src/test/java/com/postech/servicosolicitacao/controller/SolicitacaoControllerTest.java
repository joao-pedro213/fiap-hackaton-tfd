package com.postech.servicosolicitacao.controller;

import com.postech.servicosolicitacao.api.config.SecurityConfig;
import com.postech.servicosolicitacao.dto.HistoricoSolicitacaoResponse;
import com.postech.servicosolicitacao.dto.PacienteResponse;
import com.postech.servicosolicitacao.dto.SolicitacaoResponse;
import com.postech.servicosolicitacao.entity.StatusSolicitacao;
import com.postech.servicosolicitacao.helpers.JsonReaderUtil;
import com.postech.servicosolicitacao.service.SecurityService;
import com.postech.servicosolicitacao.service.SolicitacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SolicitacaoController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class SolicitacaoControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SolicitacaoService solicitacaoService;

    @MockitoBean(name = "securityService")
    private SecurityService securityService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private final JsonReaderUtil jsonReader = new JsonReaderUtil("infrastructure/solicitacao/controller");

    private static final UUID SOLICITACAO_ID = UUID.fromString("c3d4e5f6-a7b8-9012-cdef-234567890abc");

    private SolicitacaoResponse createSolicitacaoResponse(StatusSolicitacao status) {
        return new SolicitacaoResponse(
                SOLICITACAO_ID,
                new PacienteResponse(
                        UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890"),
                        "123.456.789-00", "MG-12.345.678", "Maria Silva",
                        LocalDate.of(1990, 5, 15), "(11) 99999-8888",
                        "maria@email.com", "3106200",
                        LocalDateTime.of(2026, 1, 10, 9, 0),
                        LocalDateTime.of(2026, 1, 10, 9, 0)),
                "Necessita tratamento especializado",
                false,
                status,
                LocalDateTime.of(2026, 1, 10, 9, 0),
                LocalDateTime.of(2026, 1, 10, 9, 0));
    }

    // --- POST /api/v1/solicitacao ---

    @Test
    void shouldCreateSolicitacaoComSucesso() throws Exception {
        // Given
        String requestBody = this.jsonReader.readJsonFromFile("criar-solicitacao-request.json");
        SolicitacaoResponse response = createSolicitacaoResponse(StatusSolicitacao.SUBMETIDA);
        when(this.solicitacaoService.create(any())).thenReturn(response);

        // When / Then
        this.mockMvc
                .perform(post("/api/v1/solicitacao")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(SOLICITACAO_ID.toString()))
                .andExpect(jsonPath("$.paciente.cpf").value("123.456.789-00"))
                .andExpect(jsonPath("$.justificativa").value("Necessita tratamento especializado"))
                .andExpect(jsonPath("$.criadoPorOperador").value(false))
                .andExpect(jsonPath("$.status").value("SUBMETIDA"));
    }

    @Test
    void shouldReturnBadRequestWhenCreateSolicitacaoRequestIsInvalid() throws Exception {
        // Given
        String requestBody = this.jsonReader.readJsonFromFile("criar-solicitacao-request-invalido.json");

        // When / Then
        this.mockMvc
                .perform(post("/api/v1/solicitacao")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnUnauthorizedWhenCreateWithoutAuth() throws Exception {
        // Given
        String requestBody = this.jsonReader.readJsonFromFile("criar-solicitacao-request.json");

        // When / Then
        this.mockMvc
                .perform(post("/api/v1/solicitacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }

    // --- GET /api/v1/solicitacao/{id} ---

    @Test
    void shouldFindByIdComSucesso() throws Exception {
        // Given
        SolicitacaoResponse response = createSolicitacaoResponse(StatusSolicitacao.SUBMETIDA);
        when(this.solicitacaoService.findById(SOLICITACAO_ID)).thenReturn(response);

        // When / Then
        this.mockMvc
                .perform(get("/api/v1/solicitacao/{id}", SOLICITACAO_ID)
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(SOLICITACAO_ID.toString()))
                .andExpect(jsonPath("$.status").value("SUBMETIDA"))
                .andExpect(jsonPath("$.paciente.nome").value("Maria Silva"));
    }

    @Test
    void shouldReturnUnauthorizedWhenFindByIdWithoutAuth() throws Exception {
        this.mockMvc
                .perform(get("/api/v1/solicitacao/{id}", SOLICITACAO_ID))
                .andExpect(status().isUnauthorized());
    }

    // --- GET /api/v1/solicitacao/{id}/historico ---

    @Test
    void shouldFindAllHistoryComSucesso() throws Exception {
        // Given
        List<HistoricoSolicitacaoResponse> historicos = List.of(
                new HistoricoSolicitacaoResponse(StatusSolicitacao.SUBMETIDA,
                        LocalDateTime.of(2026, 1, 10, 9, 0), "Solicitação criada"),
                new HistoricoSolicitacaoResponse(StatusSolicitacao.EM_ANALISE_MUNICIPAL,
                        LocalDateTime.of(2026, 1, 11, 10, 0), "Encaminhada para análise"));
        when(this.solicitacaoService.findAllHistory(SOLICITACAO_ID)).thenReturn(historicos);

        // When / Then
        this.mockMvc
                .perform(get("/api/v1/solicitacao/{id}/historico", SOLICITACAO_ID)
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].status").value("SUBMETIDA"))
                .andExpect(jsonPath("$[0].observacao").value("Solicitação criada"))
                .andExpect(jsonPath("$[1].status").value("EM_ANALISE_MUNICIPAL"));
    }

    // --- GET /api/v1/solicitacao ---

    @Test
    void shouldFindAllComSucessoQuandoOperador() throws Exception {
        // Given
        SolicitacaoResponse response = createSolicitacaoResponse(StatusSolicitacao.SUBMETIDA);
        when(this.securityService.isOperador()).thenReturn(true);
        when(this.solicitacaoService.findAll(eq(StatusSolicitacao.SUBMETIDA), eq(0), eq(20)))
                .thenReturn(new PageImpl<>(List.of(response), PageRequest.of(0, 20), 1));

        // When / Then
        this.mockMvc
                .perform(get("/api/v1/solicitacao")
                        .with(jwt())
                        .param("status", "SUBMETIDA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(SOLICITACAO_ID.toString()))
                .andExpect(jsonPath("$.content[0].status").value("SUBMETIDA"));
    }

    @Test
    void shouldReturnForbiddenWhenFindAllAsNonOperador() throws Exception {
        // Given
        when(this.securityService.isOperador()).thenReturn(false);

        // When / Then
        this.mockMvc
                .perform(get("/api/v1/solicitacao")
                        .with(jwt()))
                .andExpect(status().isForbidden());
    }

    // --- PATCH /api/v1/solicitacao/{id}/status ---

    @Test
    void shouldUpdateStatusComSucessoQuandoOperador() throws Exception {
        // Given
        String requestBody = this.jsonReader.readJsonFromFile("atualizar-status-request.json");
        SolicitacaoResponse response = createSolicitacaoResponse(StatusSolicitacao.EM_ANALISE_MUNICIPAL);
        when(this.securityService.isOperador()).thenReturn(true);
        when(this.solicitacaoService.updateStatus(eq(SOLICITACAO_ID), any())).thenReturn(response);

        // When / Then
        this.mockMvc
                .perform(patch("/api/v1/solicitacao/{id}/status", SOLICITACAO_ID)
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(SOLICITACAO_ID.toString()))
                .andExpect(jsonPath("$.status").value("EM_ANALISE_MUNICIPAL"));
    }

    @Test
    void shouldReturnForbiddenWhenUpdateStatusAsNonOperador() throws Exception {
        // Given
        String requestBody = this.jsonReader.readJsonFromFile("atualizar-status-request.json");
        when(this.securityService.isOperador()).thenReturn(false);

        // When / Then
        this.mockMvc
                .perform(patch("/api/v1/solicitacao/{id}/status", SOLICITACAO_ID)
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnBadRequestWhenUpdateStatusRequestIsInvalid() throws Exception {
        // Given
        String requestBody = this.jsonReader.readJsonFromFile("atualizar-status-request-invalido.json");
        when(this.securityService.isOperador()).thenReturn(true);

        // When / Then
        this.mockMvc
                .perform(patch("/api/v1/solicitacao/{id}/status", SOLICITACAO_ID)
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnUnauthorizedWhenUpdateStatusWithoutAuth() throws Exception {
        // Given
        String requestBody = this.jsonReader.readJsonFromFile("atualizar-status-request.json");

        // When / Then
        this.mockMvc
                .perform(patch("/api/v1/solicitacao/{id}/status", SOLICITACAO_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }
}
