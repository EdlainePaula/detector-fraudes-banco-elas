package br.com.bancoelas.dto;

import br.com.bancoelas.model.AlertaFraude;
import br.com.bancoelas.model.StatusAlerta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record AlertaFraudeResponse(
        Long id,
        Long transacaoId,
        String contaOrigem,
        BigDecimal valor,
        double probabilidade,
        List<String> motivos,
        LocalDateTime dataHora,
        StatusAlerta status) {

    public static AlertaFraudeResponse de(AlertaFraude alerta) {
        return new AlertaFraudeResponse(
                alerta.getId(),
                alerta.getTransacao().getId(),
                alerta.getTransacao().getContaOrigem().getNumero(),
                alerta.getTransacao().getValor(),
                alerta.getProbabilidade(),
                alerta.getMotivos(),
                alerta.getDataHora(),
                alerta.getStatus());
    }
}