package br.com.bancoelas.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class MotivosFraude {

    private MotivosFraude() {
    }

    public static List<String> gerar(LocalDateTime dataHora,
                                     long idadeContaDestinoDias,
                                     boolean destinoNovo,
                                     long transacoes24h,
                                     BigDecimal valor,
                                     BigDecimal saldoAntes) {
        List<String> motivos = new ArrayList<>();

        if (dataHora.getHour() < 4) {
            motivos.add("Transação feita de madrugada (entre 0h e 4h)");
        }
        if (idadeContaDestinoDias >= 0 && idadeContaDestinoDias < 30) {
            motivos.add("Conta de destino criada há menos de 30 dias");
        }
        if (destinoNovo) {
            motivos.add("Primeira transferência para este destino");
        }
        if (transacoes24h >= 5) {
            motivos.add("Muitas transações nas últimas 24h");
        }
        if (saldoAntes != null && saldoAntes.signum() > 0
                && valor.compareTo(saldoAntes.multiply(new BigDecimal("0.5"))) >= 0) {
            motivos.add("Valor alto em relação ao saldo");
        }
        return motivos;
    }
}