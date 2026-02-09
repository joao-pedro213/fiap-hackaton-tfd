package com.postech.servicosolicitacao.repository;

import com.postech.servicosolicitacao.entity.Solicitacao;
import com.postech.servicosolicitacao.entity.StatusSolicitacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SolicitacaoRepository extends JpaRepository<Solicitacao, UUID> {
    Page<Solicitacao> findByStatus(StatusSolicitacao status, Pageable pageable);

    List<Solicitacao> findByPacienteCpf(String cpf);

    List<Solicitacao> findByPacienteCpfAndStatus(String cpf, StatusSolicitacao status);
}
