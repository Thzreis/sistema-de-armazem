package br.cesupa.armazem.util;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.TableColumn;

import java.util.function.Function;

public final class Tabelas {

    private Tabelas() {
    }

    /** Define como o texto de uma coluna é obtido a partir do objeto da linha. */
    public static <T> void configurar(TableColumn<T, String> coluna, Function<T, String> texto) {
        coluna.setCellValueFactory(celula -> new ReadOnlyStringWrapper(texto.apply(celula.getValue())));
    }
}
