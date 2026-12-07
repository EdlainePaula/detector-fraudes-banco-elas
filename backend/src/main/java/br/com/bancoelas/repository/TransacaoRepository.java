package br.com.bancoelas.repository;

import br.com.bancoelas.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {
    List<Transacao> findByContaOrigemId(Long contaId);
    List<Transacao> findByStatus(br.com.bancoelas.model.StatusTransacao status);
}