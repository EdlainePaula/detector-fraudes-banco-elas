package br.com.bancoelas.service;

import br.com.bancoelas.dto.ResultadoAnalise;
import br.com.bancoelas.exception.RecursoNaoEncontradoException;
import br.com.bancoelas.exception.RegraNegocioException;
import br.com.bancoelas.model.AlertaFraude;
import br.com.bancoelas.model.Conta;
import br.com.bancoelas.model.StatusAlerta;
import br.com.bancoelas.model.StatusTransacao;
import br.com.bancoelas.model.Transacao;
import br.com.bancoelas.repository.AlertaFraudeRepository;
import br.com.bancoelas.repository.ContaRepository;
import br.com.bancoelas.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertaFraudeService {

    private final AlertaFraudeRepository alertaRepo;
    private final TransacaoRepository transacaoRepo;
    private final ContaRepository contaRepo;

    public AlertaFraudeService(AlertaFraudeRepository alertaRepo,
                               TransacaoRepository transacaoRepo,
                               ContaRepository contaRepo) {
        this.alertaRepo = alertaRepo;
        this.transacaoRepo = transacaoRepo;
        this.contaRepo = contaRepo;
    }

    @Transactional
    public AlertaFraude criar(Transacao transacao, ResultadoAnalise resultado) {
        AlertaFraude alerta = new AlertaFraude(transacao, resultado.probabilidade(), resultado.motivos());
        return alertaRepo.save(alerta);
    }

    public List<AlertaFraude> listar(StatusAlerta status) {
        if (status == null) {
            return alertaRepo.findAll();
        }
        return alertaRepo.findByStatus(status);
    }

    @Transactional
    public AlertaFraude confirmarFraude(Long id) {
        AlertaFraude alerta = buscarPendente(id);
        Transacao transacao = alerta.getTransacao();
        transacao.setStatus(StatusTransacao.REJEITADA);
        transacaoRepo.save(transacao);
        alerta.setStatus(StatusAlerta.CONFIRMADA);
        return alertaRepo.save(alerta);
    }

    @Transactional
    public AlertaFraude liberarTransacao(Long id) {
        AlertaFraude alerta = buscarPendente(id);
        Transacao transacao = alerta.getTransacao();

        Conta origem = transacao.getContaOrigem();
        Conta destino = transacao.getContaDestino();

        if (origem.getSaldo().compareTo(transacao.getValor()) < 0) {
            throw new RegraNegocioException("Saldo insuficiente para liberar a transação.");
        }

        origem.setSaldo(origem.getSaldo().subtract(transacao.getValor()));
        contaRepo.save(origem);
        if (destino != null) {
            destino.setSaldo(destino.getSaldo().add(transacao.getValor()));
            contaRepo.save(destino);
        }

        transacao.setStatus(StatusTransacao.APROVADA);
        transacao.setMotivoRetencao(null);
        transacaoRepo.save(transacao);

        alerta.setStatus(StatusAlerta.DESCARTADA);
        return alertaRepo.save(alerta);
    }

        public AlertaFraude buscar(Long id) {
        return alertaRepo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Alerta " + id + " não encontrado."));
    }
    
    private AlertaFraude buscarPendente(Long id) {
        AlertaFraude alerta = alertaRepo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Alerta " + id + " não encontrado."));
        if (alerta.getStatus() != StatusAlerta.PENDENTE) {
            throw new RegraNegocioException("Este alerta já foi analisado e não pode ser analisado de novo.");
        }
        return alerta;
    }
}