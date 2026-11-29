package br.cesupa.armazem.modelo;

import br.cesupa.armazem.excecao.RegraNegocioException;

/** Validações da RN01, compartilhadas pelas classes do modelo. */
final class Validador {

    private static final int TAMANHO_MINIMO_NOME = 3;

    private Validador() {
    }

    static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new RegraNegocioException(mensagem);
        }
    }

    static String nome(String valor, String campo) {
        exigir(valor != null && valor.trim().length() >= TAMANHO_MINIMO_NOME,
                campo + " deve ter no mínimo " + TAMANHO_MINIMO_NOME + " caracteres.");
        return valor.trim();
    }

    static String obrigatorio(String valor, String campo) {
        exigir(valor != null && !valor.isBlank(), campo + " deve ser informado(a).");
        return valor.trim();
    }

    static double positivo(double valor, String campo) {
        exigir(Double.isFinite(valor) && valor > 0, campo + " deve ser maior que zero.");
        return valor;
    }

    static int positivo(int valor, String campo) {
        exigir(valor > 0, campo + " deve ser maior que zero.");
        return valor;
    }

    static int naoNegativo(int valor, String campo) {
        exigir(valor >= 0, campo + " deve ser maior ou igual a zero.");
        return valor;
    }
}
