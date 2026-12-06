package br.com.bancoelas.exception;

/**
 * Lance esta exceção quando uma REGRA DE NEGÓCIO for quebrada.
 * Ela vira HTTP 422 com a sua mensagem, por exemplo:
 *
 *   throw new RegraNegocioException("Saldo insuficiente para esta transferência");
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
