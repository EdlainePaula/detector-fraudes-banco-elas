package br.com.bancoelas.service;

import br.com.bancoelas.dto.ResultadoAnalise;
import br.com.bancoelas.model.Transacao;

public interface AnaliseFraudeService {

    ResultadoAnalise analisar(Transacao transacao);
}