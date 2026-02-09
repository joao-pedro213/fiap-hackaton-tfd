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
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDateTime;
import java.util.List;

@Mapper(componentModel = "spring", uses = PacienteMapper.class, imports = {StatusSolicitacao.class, LocalDateTime.class})
public interface SolicitacaoMapper {
    SolicitacaoResponse toResponse(Solicitacao solicitacao);

    HistoricoSolicitacaoResponse toHistoricoResponse(HistoricoSolicitacao historico);

    List<HistoricoSolicitacaoResponse> toHistoricoResponseList(List<HistoricoSolicitacao> historico);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "criadoPor", ignore = true)
    @Mapping(target = "dataAtualizacao", ignore = true)
    @Mapping(target = "atualizadoPor", ignore = true)
    @Mapping(source = "request.justificativa", target = "justificativa")
    @Mapping(target = "status", expression = "java(StatusSolicitacao.SUBMETIDA)")
    Solicitacao toSolicitacao(Paciente paciente, CriarSolicitacaoRequest request, boolean criadoPorOperador);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "observacao", ignore = true)
    @Mapping(target = "status", expression = "java(StatusSolicitacao.SUBMETIDA)")
    @Mapping(target = "data", expression = "java(LocalDateTime.now())")
    HistoricoSolicitacao toHistoricoSolicitacao(Solicitacao solicitacao, String usuarioSub);

    @Mapping(target = "id", ignore = true)
    @Mapping(source = "request.novoStatus", target = "status")
    @Mapping(source = "request.observacao", target = "observacao")
    @Mapping(target = "data", expression = "java(LocalDateTime.now())")
    HistoricoSolicitacao toHistoricoSolicitacao(Solicitacao solicitacao, AtualizarStatusRequest request, String usuarioSub);

    @Mapping(source = "historico.solicitacao.id", target = "idSolicitacao")
    @Mapping(source = "paciente.id", target = "idPaciente")
    @Mapping(source = "paciente.nome", target = "nomePaciente")
    @Mapping(source = "paciente.email", target = "emailPaciente")
    @Mapping(source = "paciente.telefone", target = "telefonePaciente")
    @Mapping(source = "historico.status", target = "status")
    @Mapping(source = "historico.observacao", target = "observacao")
    AlteracaoStatusSolicitacaoEvent toAlteracaoStatusSolicitacaoEvent(Paciente paciente, HistoricoSolicitacao historico);
}
