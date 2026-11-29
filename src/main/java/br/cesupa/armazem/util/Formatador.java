package br.cesupa.armazem.util;

import br.cesupa.armazem.excecao.RegraNegocioException;

import java.time.format.DateTimeFormatter;

/** Conversão entre os textos da interface e os valores do modelo. */
public final class Formatador {

    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Formatador() {
    }

    public static String moeda(double valor) {
        return String.format("R$ %,.2f", valor);
    }

    public static String peso(double valor) {
        return String.format("%,.2f kg", valor);
    }

    /** Aceita vírgula ou ponto como separador decimal. */
    public static double lerDecimal(String texto, String campo) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new RegraNegocioException(campo + " deve ser um número.");
        }
    }

    public static int lerInteiro(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new RegraNegocioException(campo + " deve ser um número inteiro.");
        }
    }
}
