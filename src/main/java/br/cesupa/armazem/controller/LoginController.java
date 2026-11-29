package br.cesupa.armazem.controller;

import br.cesupa.armazem.modelo.Perfil;
import br.cesupa.armazem.modelo.Usuario;
import br.cesupa.armazem.util.Alertas;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController extends ControllerBase {

    @FXML private TextField campoEmail;
    @FXML private PasswordField campoSenha;
    @FXML private TextField campoNovoNome;
    @FXML private TextField campoNovoEmail;
    @FXML private PasswordField campoNovaSenha;
    @FXML private ComboBox<Perfil> comboPerfil;

    @Override
    protected void aoAbrir(Usuario usuario) {
        comboPerfil.getItems().setAll(Perfil.values());
        comboPerfil.getSelectionModel().selectFirst();
    }

    @FXML
    private void entrar() {
        executar(() -> {
            Usuario usuario = getSistema().autenticar(campoEmail.getText(), campoSenha.getText());
            getNavegador().abrirTelaPrincipal(usuario);
        });
    }

    @FXML
    private void cadastrar() {
        executar(() -> {
            Usuario usuario = getSistema().cadastrarUsuario(comboPerfil.getValue(), campoNovoNome.getText(),
                    campoNovoEmail.getText(), campoNovaSenha.getText());
            getSistema().salvar();
            Alertas.informacao("Usuário cadastrado com sucesso!");
            getNavegador().abrirTelaPrincipal(usuario);
        });
    }
}
