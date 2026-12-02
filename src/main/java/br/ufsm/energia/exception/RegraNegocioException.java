package br.ufsm.energia.exception;

/**
 * Lançada pela service quando uma regra de negócio é violada.
 * O {@code TratadorDeErros} transforma em 400 Bad Request.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
