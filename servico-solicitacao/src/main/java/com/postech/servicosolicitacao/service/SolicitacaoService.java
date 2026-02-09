package com.postech.servicosolicitacao.service;

import com.postech.servicosolicitacao.dto.AlteracaoStatusSolicitacaoEvent;
import com.postech.servicosolicitacao.dto.AtualizarStatusRequest;
import com.postech.servicosolicitacao.dto.CriarSolicitacaoRequest;
import com.postech.servicosolicitacao.dto.HistoricoSolicitacaoResponse;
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
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class SolicitacaoService {
    private final SolicitacaoRepository solicitacaoRepository;
    private final HistoricoSolicitacaoRepository historicoRepository;
    private final PacienteRepository pacienteRepository;
    private final SolicitacaoMapper solicitacaoMapper;
    private final SecurityService securityService;
    private final SolicitacaoMessageProducer messageProducer;

    @Transactional
    public SolicitacaoResponse create(CriarSolicitacaoRequest request) {
        Paciente paciente = this.pacienteRepository
                .findById(request.pacienteId())
                .orElseThrow(() -> new PacienteNaoEncontradoException(request.pacienteId()));
        Solicitacao solicitacao = this.solicitacaoMapper
                .toSolicitacao(paciente, request, this.securityService.isOperador());
        solicitacao = this.solicitacaoRepository.save(solicitacao);
        HistoricoSolicitacao historico = this.solicitacaoMapper
                .toHistoricoSolicitacao(solicitacao, this.securityService.getTokenSub());
        this.historicoRepository.save(historico);
        AlteracaoStatusSolicitacaoEvent event = this.solicitacaoMapper
                .toAlteracaoStatusSolicitacaoEvent(solicitacao.getPaciente(), historico);
        this.messageProducer.sendMessage(event);
        return this.solicitacaoMapper.toResponse(solicitacao);
    }

    @Transactional(readOnly = true)
    public SolicitacaoResponse findById(UUID id) {
        Solicitacao solicitacao = this.solicitacaoRepository
                .findById(id)
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException(id));
        return this.solicitacaoMapper.toResponse(solicitacao);
    }

    @Transactional(readOnly = true)
    public List<HistoricoSolicitacaoResponse> findAllHistory(UUID solicitacaoId) {
        if (!this.solicitacaoRepository.existsById(solicitacaoId)) {
            throw new SolicitacaoNaoEncontradaException(solicitacaoId);
        }
        List<HistoricoSolicitacao> historico = this.historicoRepository.findBySolicitacaoIdOrderByDataAsc(solicitacaoId);
        return this.solicitacaoMapper.toHistoricoResponseList(historico);
    }

    @Transactional(readOnly = true)
    public Page<SolicitacaoResponse> findAll(StatusSolicitacao status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Solicitacao> solicitacoes;
        if (status != null) {
            solicitacoes = this.solicitacaoRepository.findByStatus(status, pageable);
        } else {
            solicitacoes = this.solicitacaoRepository.findAll(pageable);
        }
        return solicitacoes.map(this.solicitacaoMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> findAllByCurrentUser(StatusSolicitacao status) {
        String cpf = this.securityService.getPreferredUsername();
        List<Solicitacao> solicitacoes;
        if (status != null) {
            solicitacoes = this.solicitacaoRepository.findByPacienteCpfAndStatus(cpf, status);
        } else {
            solicitacoes = this.solicitacaoRepository.findByPacienteCpf(cpf);
        }
        return solicitacoes.stream().map(this.solicitacaoMapper::toResponse).toList();
    }

    @Transactional
    public SolicitacaoResponse updateStatus(UUID id, AtualizarStatusRequest request) {
        Solicitacao solicitacao = this.solicitacaoRepository
                .findById(id)
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException(id));
        solicitacao = this.solicitacaoRepository.save(solicitacao.toBuilder().status(request.novoStatus()).build());
        HistoricoSolicitacao historico = this.solicitacaoMapper
                .toHistoricoSolicitacao(solicitacao, request, this.securityService.getTokenSub());
        this.historicoRepository.save(historico);
        AlteracaoStatusSolicitacaoEvent event = this.solicitacaoMapper
                .toAlteracaoStatusSolicitacaoEvent(solicitacao.getPaciente(), historico);
        this.messageProducer.sendMessage(event);
        return this.solicitacaoMapper.toResponse(solicitacao);
    }
}
