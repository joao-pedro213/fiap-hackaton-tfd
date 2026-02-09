package com.postech.servicosolicitacao.controller;

import com.postech.servicosolicitacao.dto.CriarPacienteRequest;
import com.postech.servicosolicitacao.dto.PacienteResponse;
import com.postech.servicosolicitacao.service.PacienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/paciente")
@RequiredArgsConstructor
public class PacienteController {
    private final PacienteService pacienteService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<PacienteResponse> criar(@Valid @RequestBody CriarPacienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.pacienteService.create(request));
    }
}
