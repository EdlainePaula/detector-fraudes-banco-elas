package br.com.bancoelas.repository;

import br.com.bancoelas.model.StatusTransacao;
import br.com.bancoelas.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {
    List<Transacao> findByContaOrigemId(Long contaId);

    List<Transacao> findByStatus(StatusTransacao status);

    long countByContaOrigemIdAndDataCriacaoAfter(Long contaId, LocalDateTime desde);

    boolean existsByContaOrigemIdAndContaDestinoIdAndStatus(Long origemId, Long destinoId, StatusTransacao status);
}