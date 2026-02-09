package com.postech.servicosolicitacao.repository;

import com.postech.servicosolicitacao.entity.HistoricoSolicitacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HistoricoSolicitacaoRepository extends JpaRepository<HistoricoSolicitacao, UUID> {

    List<HistoricoSolicitacao> findBySolicitacaoIdOrderByDataAsc(UUID solicitacaoId);
}
