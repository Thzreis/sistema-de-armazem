package br.cesupa.armazem.controller;

import br.cesupa.armazem.excecao.PersistenciaException;
import br.cesupa.armazem.modelo.Perfil;
import br.cesupa.armazem.modelo.SistemaArmazem;
import br.cesupa.armazem.modelo.Usuario;
import br.cesupa.armazem.util.Alertas;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

/** Controla a troca de telas na janela principal. */
public class Navegador {

    private static final String PASTA = "/br/cesupa/armazem/";
    private static final Map<Perfil, String> TELA_POR_PERFIL = Map.of(
            Perfil.CLIENTE, "cliente.fxml",
            Perfil.GERENTE, "gerente.fxml");

    private final Stage janela;
    private final SistemaArmazem sistema;

    public Navegador(Stage janela, SistemaArmazem sistema) {
        this.janela = janela;
        this.sistema = sistema;
        janela.setTitle("Sistema de Gestão de Armazém");
        janela.setOnCloseRequest(this::aoFechar);
    }

    public void abrirLogin() {
        abrir("login.fxml", null);
    }

    public void abrirTelaPrincipal(Usuario usuario) {
        abrir(TELA_POR_PERFIL.get(usuario.getPerfil()), usuario);
    }

    private void abrir(String arquivo, Usuario usuario) {
        try {
            FXMLLoader carregador = new FXMLLoader(getClass().getResource(PASTA + arquivo));
            Parent raiz = carregador.load();
            ControllerBase controller = carregador.getController();
            controller.configurar(sistema, this, usuario);
            exibir(raiz);
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao abrir a tela " + arquivo, e);
        }
    }

    private void exibir(Parent raiz) {
        if (janela.getScene() == null) {
            Scene cena = new Scene(raiz, 1150, 720);
            cena.getStylesheets().add(getClass().getResource(PASTA + "estilo.css").toExternalForm());
            janela.setScene(cena);
        } else {
            janela.getScene().setRoot(raiz);
        }
        janela.show();
    }

    private void aoFechar(WindowEvent evento) {
        if (!sistema.possuiAlteracoesPendentes()) {
            return;
        }
        Alertas.RespostaSalvar resposta = Alertas.perguntarSalvar();
        if (resposta == Alertas.RespostaSalvar.CANCELAR) {
            evento.consume();
        } else if (resposta == Alertas.RespostaSalvar.SALVAR) {
            salvarAntesDeFechar(evento);
        }
    }

    private void salvarAntesDeFechar(WindowEvent evento) {
        try {
            sistema.salvar();
        } catch (PersistenciaException e) {
            Alertas.erro(e.getMessage());
            evento.consume();
        }
    }
}
