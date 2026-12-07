package br.com.bancoelas.dto;

import java.math.BigDecimal;

public record TransacaoRequestDTO(
    Long contaOrigemId,
    Long contaDestinoId,
    Long contaId,
    BigDecimal valor,
    String descricao
) {}
