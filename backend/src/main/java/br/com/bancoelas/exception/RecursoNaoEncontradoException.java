package br.com.bancoelas.exception;

/**
 * Lance esta exceção quando algo buscado por id/número não existir.
 * Ela vira HTTP 404, por exemplo:
 *
 *   throw new RecursoNaoEncontradoException("Transação 42 não encontrada");
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
