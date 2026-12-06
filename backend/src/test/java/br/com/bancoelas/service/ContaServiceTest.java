package br.com.bancoelas.service;

import br.com.bancoelas.dto.ContaRequest;
import br.com.bancoelas.dto.ContaResponse;
import br.com.bancoelas.exception.RecursoNaoEncontradoException;
import br.com.bancoelas.exception.RegraNegocioException;
import br.com.bancoelas.model.Conta;
import br.com.bancoelas.model.StatusConta;
import br.com.bancoelas.model.TipoConta;
import br.com.bancoelas.repository.ContaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * MOLDE de teste unitário: testa SÓ o service, com o repository "de mentira" (mock).
 * Padrão: um teste para o caminho feliz e um para cada regra quebrada.
 */
@ExtendWith(MockitoExtension.class)
class ContaServiceTest {

    @Mock
    private ContaRepository contaRepository;

    @InjectMocks
    private ContaService contaService;

    @Test
    @DisplayName("Cria a conta quando o número ainda não existe")
    void criaConta() {
        ContaRequest request = new ContaRequest("12345-6", TipoConta.CORRENTE, new BigDecimal("100.00"));
        when(contaRepository.existsByNumero("12345-6")).thenReturn(false);
        when(contaRepository.save(any(Conta.class))).thenAnswer(inv -> inv.getArgument(0));

        ContaResponse resposta = contaService.criar(request);

        assertThat(resposta.numero()).isEqualTo("12345-6");
        assertThat(resposta.status()).isEqualTo(StatusConta.ATIVA);
        assertThat(resposta.saldo()).isEqualByComparingTo("100.00");
    }

    @Test
    @DisplayName("Regra 1: não cria conta com número repetido")
    void naoCriaContaComNumeroRepetido() {
        ContaRequest request = new ContaRequest("12345-6", TipoConta.CORRENTE, BigDecimal.ZERO);
        when(contaRepository.existsByNumero("12345-6")).thenReturn(true);

        assertThatThrownBy(() -> contaService.criar(request))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Já existe uma conta");
        verify(contaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Regra 2: não encerra conta com saldo")
    void naoEncerraContaComSaldo() {
        Conta conta = new Conta("12345-6", TipoConta.CORRENTE, new BigDecimal("10.00"));
        when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));

        assertThatThrownBy(() -> contaService.encerrar(1L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("saldo zerado");
        assertThat(conta.getStatus()).isEqualTo(StatusConta.ATIVA);
    }

    @Test
    @DisplayName("Encerra conta com saldo zerado")
    void encerraContaZerada() {
        Conta conta = new Conta("12345-6", TipoConta.CORRENTE, BigDecimal.ZERO);
        when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));

        contaService.encerrar(1L);

        assertThat(conta.getStatus()).isEqualTo(StatusConta.ENCERRADA);
    }

    @Test
    @DisplayName("Conta encerrada não pode mudar de status")
    void contaEncerradaNaoMudaStatus() {
        Conta conta = new Conta("12345-6", TipoConta.CORRENTE, BigDecimal.ZERO);
        conta.setStatus(StatusConta.ENCERRADA);
        when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));

        assertThatThrownBy(() -> contaService.alterarStatus(1L, StatusConta.ATIVA))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    @DisplayName("Busca por id inexistente devolve 404 (RecursoNaoEncontradoException)")
    void buscaInexistente() {
        when(contaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> contaService.buscarPorId(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
