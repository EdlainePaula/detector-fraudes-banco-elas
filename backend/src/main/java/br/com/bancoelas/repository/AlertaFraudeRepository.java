package br.com.bancoelas.repository;

import br.com.bancoelas.model.AlertaFraude;
import br.com.bancoelas.model.StatusAlerta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlertaFraudeRepository extends JpaRepository<AlertaFraude, Long> {

    List<AlertaFraude> findByStatus(StatusAlerta status);

    Optional<AlertaFraude> findByTransacaoId(Long transacaoId);
}