package br.com.bancoelas.config;

import br.com.bancoelas.model.Conta;
import br.com.bancoelas.model.TipoConta;
import br.com.bancoelas.repository.ContaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Popula o banco com dados de exemplo quando ele está vazio,
 * para todas testarem com os mesmos dados (Swagger, front, assistente).
 * Cada parte pode acrescentar seus dados aqui (clientes, transações, usuários...).
 * Não roda nos testes (perfil "test").
 */
@Component
@Profile("!test")
public class DadosIniciais implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciais.class);

    private final ContaRepository contaRepository;

    public DadosIniciais(ContaRepository contaRepository) {
        this.contaRepository = contaRepository;
    }

    @Override
    public void run(String... args) {
        if (contaRepository.count() > 0) {
            return;
        }

        contaRepository.saveAll(List.of(
                new Conta("10001-1", TipoConta.CORRENTE, new BigDecimal("5200.00")),
                new Conta("10002-2", TipoConta.CORRENTE, new BigDecimal("830.50")),
                new Conta("10003-3", TipoConta.POUPANCA, new BigDecimal("12000.00")),
                new Conta("10004-4", TipoConta.CORRENTE, new BigDecimal("150.00"))
        ));
        log.info("Dados iniciais criados: {} contas", contaRepository.count());
    }
}
