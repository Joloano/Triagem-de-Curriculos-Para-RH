package br.ufsm.triagem.exception;

/** O pedido é válido, mas contraria uma regra de negócio. Vira 409. */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
