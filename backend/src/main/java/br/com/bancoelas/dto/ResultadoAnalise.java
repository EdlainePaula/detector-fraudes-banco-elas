package br.com.bancoelas.dto;

import java.util.List;

public record ResultadoAnalise(
        boolean suspeita,
        double probabilidade,
        double limiar,
        List<String> motivos) {
}