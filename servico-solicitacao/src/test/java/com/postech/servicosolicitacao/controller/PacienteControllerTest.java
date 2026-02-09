package com.postech.servicosolicitacao.controller;

import com.postech.servicosolicitacao.api.config.SecurityConfig;
import com.postech.servicosolicitacao.dto.PacienteResponse;
import com.postech.servicosolicitacao.exception.PacienteJaCadastradoException;
import com.postech.servicosolicitacao.helpers.JsonReaderUtil;
import com.postech.servicosolicitacao.service.PacienteService;
import com.postech.servicosolicitacao.service.SecurityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PacienteController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class PacienteControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PacienteService pacienteService;

    @MockitoBean
    private SecurityService securityService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private final JsonReaderUtil jsonReader = new JsonReaderUtil("infrastructure/paciente/controller");

    @Test
    void shouldCriarPacienteComSucesso() throws Exception {
        // Given
        String requestBody = this.jsonReader.readJsonFromFile("criar-paciente-request.json");
        PacienteResponse response = new PacienteResponse(
                UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890"),
                "123.456.789-00",
                "MG-12.345.678",
                "Maria Silva",
                LocalDate.of(1990, 5, 15),
                "(11) 99999-8888",
                "maria@email.com",
                "3106200",
                LocalDateTime.of(2026, 1, 10, 9, 0),
                LocalDateTime.of(2026, 1, 10, 9, 0));
        when(this.pacienteService.create(any())).thenReturn(response);

        // When / Then
        this.mockMvc
                .perform(post("/api/v1/paciente")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("a1b2c3d4-e5f6-7890-abcd-ef1234567890"))
                .andExpect(jsonPath("$.cpf").value("123.456.789-00"))
                .andExpect(jsonPath("$.rg").value("MG-12.345.678"))
                .andExpect(jsonPath("$.nome").value("Maria Silva"))
                .andExpect(jsonPath("$.dataNascimento").value("1990-05-15"))
                .andExpect(jsonPath("$.telefone").value("(11) 99999-8888"))
                .andExpect(jsonPath("$.email").value("maria@email.com"))
                .andExpect(jsonPath("$.municipioResidencia").value("3106200"))
                .andExpect(jsonPath("$.dataCriacao").value("2026-01-10T09:00:00"))
                .andExpect(jsonPath("$.dataAtualizacao").value("2026-01-10T09:00:00"));
    }

    @Test
    void shouldReturnBadRequestWhenRequestBodyIsInvalid() throws Exception {
        // Given
        String requestBody = this.jsonReader.readJsonFromFile("criar-paciente-request-invalido.json");

        // When / Then
        this.mockMvc
                .perform(post("/api/v1/paciente")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldThrowWhenCpfJaCadastrado() throws Exception {
        // Given
        String requestBody = this.jsonReader.readJsonFromFile("criar-paciente-request.json");
        when(this.pacienteService.create(any()))
                .thenThrow(new PacienteJaCadastradoException("123.456.789-00"));

        // When / Then
        this.mockMvc
                .perform(post("/api/v1/paciente")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnUnauthorizedWhenNotAuthenticated() throws Exception {
        // Given
        String requestBody = this.jsonReader.readJsonFromFile("criar-paciente-request.json");

        // When / Then
        this.mockMvc
                .perform(post("/api/v1/paciente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }
}
