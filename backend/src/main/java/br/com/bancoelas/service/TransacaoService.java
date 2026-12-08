package br.com.bancoelas.service;

import br.com.bancoelas.dto.TransacaoRequestDTO;
import br.com.bancoelas.dto.ResultadoAnalise;
import br.com.bancoelas.exception.RegraNegocioException;
import br.com.bancoelas.model.*;
import br.com.bancoelas.repository.ContaRepository;
import br.com.bancoelas.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

@Service
public class TransacaoService {
    private final ContaRepository contaRepo;
    private final TransacaoRepository transacaoRepo;
    private final AnaliseFraudeService analiseFraudeService;
    private final AlertaFraudeService alertaFraudeService;

    public TransacaoService(ContaRepository contaRepo, TransacaoRepository transacaoRepo,
                            AnaliseFraudeService analiseFraudeService,
                            AlertaFraudeService alertaFraudeService) {
        this.contaRepo = contaRepo;
        this.transacaoRepo = transacaoRepo;
        this.analiseFraudeService = analiseFraudeService;
        this.alertaFraudeService = alertaFraudeService;
    }

    public List<Transacao> listarRetidas() {
        return transacaoRepo.findByStatus(StatusTransacao.RETIDA);
    }

    @Transactional
    public Transacao pix(TransacaoRequestDTO dto) {
        return executar(dto.contaOrigemId(), dto.contaDestinoId(), dto.valor(), TipoTransacao.PIX, dto.descricao());
    }

    @Transactional
    public Transacao ted(TransacaoRequestDTO dto) {
        return executar(dto.contaOrigemId(), dto.contaDestinoId(), dto.valor(), TipoTransacao.TED, dto.descricao());
    }

    @Transactional
    public Transacao deposito(TransacaoRequestDTO dto) {
        validarValor(dto.valor());
        Conta conta = buscarConta(dto.contaId());
        conta.setSaldo(conta.getSaldo().add(dto.valor()));
        contaRepo.save(conta);
        return salvarTransacao(null, conta, TipoTransacao.DEPOSITO, dto.valor(), StatusTransacao.APROVADA, null, dto.descricao());
    }

    @Transactional
    public Transacao saque(TransacaoRequestDTO dto) {
        validarValor(dto.valor());
        Conta conta = buscarConta(dto.contaId());
        validarContaPodeTransacionar(conta);
        if (conta.getSaldo().compareTo(dto.valor()) < 0) {
            throw new RegraNegocioException("Saldo insuficiente para saque.");
        }
        conta.setSaldo(conta.getSaldo().subtract(dto.valor()));
        contaRepo.save(conta);
        return salvarTransacao(conta, null, TipoTransacao.SAQUE, dto.valor(), StatusTransacao.APROVADA, null, dto.descricao());
    }

    // Método principal - onde fica a Madrugada Protegida
    private Transacao executar(Long origemId, Long destinoId, BigDecimal valor, TipoTransacao tipo, String descricao) {
        validarValor(valor);
        Conta origem = buscarConta(origemId);
        Conta destino = buscarConta(destinoId);
        validarContaPodeTransacionar(origem);

        if (origem.getId().equals(destino.getId())) {
            throw new RegraNegocioException("Conta de origem e destino não podem ser iguais.");
        }
        if (origem.getSaldo().compareTo(valor) < 0) {
            throw new RegraNegocioException("Saldo insuficiente para realizar " + tipo + ".");
        }

        // 💡 MADRUGADA PROTEGIDA - 00h às 04h, Pix/TED acima de R$ 500 retém
        LocalTime agora = LocalTime.now();
        boolean isMadrugada = !agora.isBefore(LocalTime.MIDNIGHT) && agora.isBefore(LocalTime.of(4, 0));
        BigDecimal limiteMadrugada = new BigDecimal("500.00");

        if (isMadrugada && valor.compareTo(limiteMadrugada) > 0) {
            String motivo = "MADRUGADA_PROTEGIDA: " + tipo + " acima de R$ 500,00 entre 00h e 04h. Confirme com a Elô se foi você.";
            // GANCHO P3: aqui depois a P3 vai chamar o AnaliseFraudeService
            return salvarTransacao(origem, destino, tipo, valor, StatusTransacao.RETIDA, motivo, descricao);
        }

                // Parte 3: análise de fraude com o modelo de ML (API Python)
        Transacao previa = new Transacao(origem, destino, valor, tipo, descricao);
        ResultadoAnalise analise = analiseFraudeService.analisar(previa);
        if (analise.suspeita()) {
            String motivo = "ANALISE_DE_FRAUDE: " + Math.round(analise.probabilidade() * 100)
                    + "% de chance de fraude."
                    + (analise.motivos().isEmpty() ? "" : " " + String.join("; ", analise.motivos()));
            Transacao retida = salvarTransacao(origem, destino, tipo, valor, StatusTransacao.RETIDA, motivo, descricao);
            alertaFraudeService.criar(retida, analise);
            return retida;
        }
        
        origem.setSaldo(origem.getSaldo().subtract(valor));
        destino.setSaldo(destino.getSaldo().add(valor));
        contaRepo.save(origem);
        contaRepo.save(destino);
        return salvarTransacao(origem, destino, tipo, valor, StatusTransacao.APROVADA, null, descricao);
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("Valor deve ser maior que zero.");
        }
    }

    private void validarContaPodeTransacionar(Conta conta) {
        if (!conta.isAtiva()) {
            throw new RegraNegocioException("Conta bloqueada. Fale com um analista ou use o botão 'Estou sofrendo um golpe'.");
        }
    }

    private Conta buscarConta(Long id) {
        return contaRepo.findById(id)
            .orElseThrow(() -> new RegraNegocioException("Conta não encontrada: " + id));
    }

    private Transacao salvarTransacao(Conta origem, Conta destino, TipoTransacao tipo, BigDecimal valor, StatusTransacao status, String motivo, String descricao) {
        Transacao t = new Transacao();
        t.setContaOrigem(origem);
        t.setContaDestino(destino);
        t.setTipo(tipo);
        t.setValor(valor);
        t.setStatus(status);
        t.setMotivoRetencao(motivo);
        t.setDescricao(descricao);
        return transacaoRepo.save(t);
    }
}
