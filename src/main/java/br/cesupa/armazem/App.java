package br.cesupa.armazem;

import br.cesupa.armazem.controller.Navegador;
import br.cesupa.armazem.excecao.PersistenciaException;
import br.cesupa.armazem.modelo.SistemaArmazem;
import br.cesupa.armazem.persistencia.PersistenciaArquivo;
import br.cesupa.armazem.util.Alertas;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage janela) {
        try {
            SistemaArmazem sistema = new SistemaArmazem(new PersistenciaArquivo());
            new Navegador(janela, sistema).abrirLogin();
        } catch (PersistenciaException e) {
            // Sem carregar os dados o sistema não abre, para não sobrescrever o arquivo existente.
            Alertas.erro(e.getMessage());
            Platform.exit();
        }
    }
}
