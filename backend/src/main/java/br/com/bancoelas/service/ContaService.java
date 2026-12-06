package br.com.bancoelas.service;

import br.com.bancoelas.dto.ContaRequest;
import br.com.bancoelas.dto.ContaResponse;
import br.com.bancoelas.exception.RecursoNaoEncontradoException;
import br.com.bancoelas.exception.RegraNegocioException;
import br.com.bancoelas.model.Conta;
import br.com.bancoelas.model.StatusConta;
import br.com.bancoelas.repository.ContaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * MOLDE de service: AQUI ficam as regras de negócio.
 * O controller só recebe a requisição e chama o service.
 */
@Service
public class ContaService {

    private final ContaRepository contaRepository;

    public ContaService(ContaRepository contaRepository) {
        this.contaRepository = contaRepository;
    }

    @Transactional
    public ContaResponse criar(ContaRequest request) {
        // Regra de negócio 1: duas contas não podem ter o mesmo número.
        if (contaRepository.existsByNumero(request.numero())) {
            throw new RegraNegocioException("Já existe uma conta com o número " + request.numero());
        }

        Conta conta = new Conta(request.numero(), request.tipo(), request.saldoInicial());
        return ContaResponse.de(contaRepository.save(conta));
    }

    @Transactional(readOnly = true)
    public List<ContaResponse> listar() {
        return contaRepository.findAll().stream().map(ContaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ContaResponse buscarPorId(Long id) {
        return ContaResponse.de(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public ContaResponse buscarPorNumero(String numero) {
        return contaRepository.findByNumero(numero)
                .map(ContaResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta " + numero + " não encontrada"));
    }

    @Transactional
    public ContaResponse alterarStatus(Long id, StatusConta novoStatus) {
        Conta conta = buscarEntidade(id);

        if (conta.getStatus() == StatusConta.ENCERRADA) {
            throw new RegraNegocioException("Conta encerrada não pode ser reativada nem bloqueada");
        }
        if (novoStatus == StatusConta.ENCERRADA) {
            throw new RegraNegocioException("Para encerrar a conta use DELETE /api/contas/{id}");
        }

        conta.setStatus(novoStatus);
        return ContaResponse.de(conta);
    }

    @Transactional
    public void encerrar(Long id) {
        Conta conta = buscarEntidade(id);

        // Regra de negócio 2: só é possível encerrar uma conta com saldo zerado.
        if (conta.getSaldo().compareTo(BigDecimal.ZERO) != 0) {
            throw new RegraNegocioException("A conta só pode ser encerrada com saldo zerado. Saldo atual: R$ " + conta.getSaldo());
        }

        conta.setStatus(StatusConta.ENCERRADA);
    }

    /**
     * Para uso de OUTROS services (ex.: TransacaoService da Parte 2),
     * que precisam da entidade e não do DTO.
     */
    @Transactional(readOnly = true)
    public Conta buscarEntidade(Long id) {
        return contaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta " + id + " não encontrada"));
    }
}
