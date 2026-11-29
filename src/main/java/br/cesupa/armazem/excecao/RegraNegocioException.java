package br.cesupa.armazem.excecao;

/** Indica que uma operação violou uma regra de negócio; a mensagem é exibida ao usuário. */
public class RegraNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
