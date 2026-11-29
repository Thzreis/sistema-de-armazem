package br.cesupa.armazem.util;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

/** Mensagens exibidas ao usuário. */
public final class Alertas {

    /** Respostas possíveis ao fechar o sistema com alterações não salvas. */
    public enum RespostaSalvar { SALVAR, DESCARTAR, CANCELAR }

    private static final double LARGURA_MENSAGEM = 420;

    private Alertas() {
    }

    public static void erro(String mensagem) {
        criar(AlertType.ERROR, "Erro", mensagem).showAndWait();
    }

    public static void informacao(String mensagem) {
        criar(AlertType.INFORMATION, "Informação", mensagem).showAndWait();
    }

    public static boolean confirmar(String mensagem) {
        Alert alerta = criar(AlertType.CONFIRMATION, "Confirmação", mensagem);
        return alerta.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    public static RespostaSalvar perguntarSalvar() {
        ButtonType salvar = new ButtonType("Salvar", ButtonData.YES);
        ButtonType descartar = new ButtonType("Não salvar", ButtonData.NO);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonData.CANCEL_CLOSE);
        Alert alerta = criar(AlertType.CONFIRMATION, "Alterações pendentes", "Deseja salvar as alterações?");
        alerta.getButtonTypes().setAll(salvar, descartar, cancelar);

        ButtonType resposta = alerta.showAndWait().orElse(cancelar);
        if (resposta == salvar) {
            return RespostaSalvar.SALVAR;
        }
        return resposta == descartar ? RespostaSalvar.DESCARTAR : RespostaSalvar.CANCELAR;
    }

    private static Alert criar(AlertType tipo, String titulo, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        Label texto = new Label(mensagem);
        texto.setWrapText(true);
        texto.setMaxWidth(LARGURA_MENSAGEM);
        alerta.getDialogPane().setContent(texto);
        return alerta;
    }
}
