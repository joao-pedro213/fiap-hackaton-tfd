package com.postech.servicosolicitacao.controller;

import com.postech.servicosolicitacao.dto.AtualizarStatusRequest;
import com.postech.servicosolicitacao.dto.CriarSolicitacaoRequest;
import com.postech.servicosolicitacao.dto.HistoricoSolicitacaoResponse;
import com.postech.servicosolicitacao.dto.SolicitacaoResponse;
import com.postech.servicosolicitacao.entity.StatusSolicitacao;
import com.postech.servicosolicitacao.service.SolicitacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/solicitacao")
@RequiredArgsConstructor
public class SolicitacaoController {
    private final SolicitacaoService solicitacaoService;

    @PostMapping
    public ResponseEntity<SolicitacaoResponse> create(@Valid @RequestBody CriarSolicitacaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.solicitacaoService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitacaoResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.OK).body(this.solicitacaoService.findById(id));
    }

    @GetMapping("/{id}/historico")
    public ResponseEntity<List<HistoricoSolicitacaoResponse>> findAllHistory(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.OK).body(this.solicitacaoService.findAllHistory(id));
    }

    @GetMapping("/minhas")
    public ResponseEntity<List<SolicitacaoResponse>> findAllByCurrentUser(
            @RequestParam(required = false) StatusSolicitacao status) {
        return ResponseEntity.ok(this.solicitacaoService.findAllByCurrentUser(status));
    }

    @PreAuthorize("@securityService.isOperador()")
    @GetMapping
    public Page<SolicitacaoResponse> findAll(
            @RequestParam(required = false) StatusSolicitacao status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return this.solicitacaoService.findAll(status, page, size);
    }

    @PreAuthorize("@securityService.isOperador()")
    @PatchMapping("/{id}/status")
    public ResponseEntity<SolicitacaoResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody AtualizarStatusRequest request) {
        return ResponseEntity.ok(this.solicitacaoService.updateStatus(id, request));
    }
}
