package br.ufsm.energia.exception;

/**
 * Lançada pela service quando o registro procurado não existe.
 * O {@code TratadorDeErros} transforma em 404 Not Found.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
