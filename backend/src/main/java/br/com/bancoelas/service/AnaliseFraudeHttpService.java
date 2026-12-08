package br.com.bancoelas.service;

import br.com.bancoelas.dto.ResultadoAnalise;
import br.com.bancoelas.model.Conta;
import br.com.bancoelas.model.StatusTransacao;
import br.com.bancoelas.model.Transacao;
import br.com.bancoelas.repository.TransacaoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnaliseFraudeHttpService implements AnaliseFraudeService {

    private final RestClient restClient;
    private final double limiar;
    private final TransacaoRepository transacaoRepo;

    public AnaliseFraudeHttpService(
            TransacaoRepository transacaoRepo,
            @Value("${app.ml.url:http://localhost:8000}") String url,
            @Value("${app.ml.limiar:0.3}") double limiar) {
        this.transacaoRepo = transacaoRepo;
        this.restClient = RestClient.create(url);
        this.limiar = limiar;
    }

    @Override
    public ResultadoAnalise analisar(Transacao t) {
        LocalDateTime agora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Conta origem = t.getContaOrigem();
        Conta destino = t.getContaDestino();

        long idadeContaDestinoDias = -1;
        if (destino != null && destino.getDataCriacao() != null) {
            idadeContaDestinoDias = ChronoUnit.DAYS.between(destino.getDataCriacao(), agora);
        }

        int idadeCliente = 40; // usado só se a conta ainda não tiver cliente
        if (origem.getCliente() != null && origem.getCliente().getDataNascimento() != null) {
            idadeCliente = (int) ChronoUnit.YEARS.between(origem.getCliente().getDataNascimento(), LocalDate.now());
        }

        String destinoNovo = "nao";
        if (destino != null && !transacaoRepo.existsByContaOrigemIdAndContaDestinoIdAndStatus(
                origem.getId(), destino.getId(), StatusTransacao.APROVADA)) {
            destinoNovo = "sim";
        }

        long transacoes24h = transacaoRepo.countByContaOrigemIdAndDataCriacaoAfter(
                origem.getId(), agora.minusHours(24));

        Map<String, Object> corpo = new HashMap<>();
        corpo.put("data_hora", agora.toString());
        corpo.put("idade_cliente", idadeCliente);
        corpo.put("tipo_conta", origem.getTipo().name().toLowerCase());
        corpo.put("tipo_transacao", "transferencia");
        corpo.put("modalidade", t.getTipo().name().toLowerCase());
        corpo.put("categoria", t.getCategoria().name().toLowerCase());
        corpo.put("valor", t.getValor());
        corpo.put("saldo_antes", origem.getSaldo());
        corpo.put("destino_novo", destinoNovo);
        corpo.put("idade_conta_destino_dias", idadeContaDestinoDias);
        corpo.put("transacoes_24h", transacoes24h);
        corpo.put("limiar", limiar);

        try {
            Map<?, ?> resposta = restClient.post()
                    .uri("/prever")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(corpo)
                    .retrieve()
                    .body(Map.class);

            boolean suspeita = Boolean.TRUE.equals(resposta.get("suspeita"));
            double probabilidade = ((Number) resposta.get("probabilidade")).doubleValue();
            double limiarResposta = ((Number) resposta.get("limiar")).doubleValue();
                        List<String> motivos = suspeita
                    ? MotivosFraude.gerar(agora, idadeContaDestinoDias, "sim".equals(destinoNovo),
                            transacoes24h, t.getValor(), origem.getSaldo())
                    : List.of();
            return new ResultadoAnalise(suspeita, probabilidade, limiarResposta, motivos);
        } catch (Exception erro) {
            // API Python fora do ar: não derruba a transação, deixa em análise
            return new ResultadoAnalise(true, 0.0, limiar, List.of("Análise automática indisponível"));
        }
    }
}