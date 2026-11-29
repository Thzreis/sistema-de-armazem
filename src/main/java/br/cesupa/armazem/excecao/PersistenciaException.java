package br.cesupa.armazem.excecao;

/** Indica falha ao gravar ou ler os dados do sistema em arquivo. */
public class PersistenciaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
