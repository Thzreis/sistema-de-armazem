package br.cesupa.armazem.controller;

import br.cesupa.armazem.modelo.Alimento;
import br.cesupa.armazem.modelo.Bebida;
import br.cesupa.armazem.modelo.Eletronico;
import br.cesupa.armazem.modelo.Produto;
import br.cesupa.armazem.modelo.ProdutoPerecivel;
import br.cesupa.armazem.modelo.TipoProduto;
import br.cesupa.armazem.util.Formatador;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/** Formulário de produto: mostra os campos conforme o tipo e os converte em um objeto do modelo. */
public class FormularioProdutoController {

    @FXML private ComboBox<TipoProduto> comboTipo;
    @FXML private TextField campoNome;
    @FXML private TextField campoDescricao;
    @FXML private TextField campoPreco;
    @FXML private TextField campoPeso;
    @FXML private TextField campoQuantidade;
    @FXML private TextField campoMinimo;
    @FXML private TextField campoTempo;

    @FXML private GridPane painelPerecivel;
    @FXML private DatePicker campoValidade;
    @FXML private TextField campoTemperatura;

    @FXML private GridPane painelAlimento;
    @FXML private ComboBox<String> comboCategoria;
    @FXML private CheckBox checkOrganico;

    @FXML private GridPane painelBebida;
    @FXML private TextField campoVolume;
    @FXML private CheckBox checkAlcoolica;

    @FXML private GridPane painelEletronico;
    @FXML private ComboBox<Integer> comboVoltagem;
    @FXML private TextField campoGarantia;

    @FXML
    private void initialize() {
        comboTipo.getItems().setAll(TipoProduto.values());
        comboCategoria.getItems().setAll("Grãos", "Laticínios", "Carnes", "Frutas", "Verduras", "Outros");
        comboVoltagem.getItems().setAll(110, 220);
        comboTipo.valueProperty().addListener((observavel, anterior, tipo) -> mostrarCampos(tipo));
        limpar();
    }

    private void mostrarCampos(TipoProduto tipo) {
        exibir(painelPerecivel, tipo == TipoProduto.ALIMENTO || tipo == TipoProduto.BEBIDA);
        exibir(painelAlimento, tipo == TipoProduto.ALIMENTO);
        exibir(painelBebida, tipo == TipoProduto.BEBIDA);
        exibir(painelEletronico, tipo == TipoProduto.ELETRONICO);
    }

    private void exibir(Node painel, boolean visivel) {
        painel.setVisible(visivel);
        painel.setManaged(visivel);
    }

    /** Cria o produto com os dados digitados; as validações ficam a cargo do modelo. */
    public Produto criarProduto() {
        String nome = campoNome.getText();
        String descricao = campoDescricao.getText();
        double preco = Formatador.lerDecimal(campoPreco.getText(), "Preço unitário");
        double peso = Formatador.lerDecimal(campoPeso.getText(), "Peso");
        int quantidade = Formatador.lerInteiro(campoQuantidade.getText(), "Quantidade em estoque");
        int minimo = Formatador.lerInteiro(campoMinimo.getText(), "Estoque mínimo");
        int tempo = Formatador.lerInteiro(campoTempo.getText(), "Tempo de separação");

        return switch (comboTipo.getValue()) {
            case ALIMENTO -> new Alimento(nome, descricao, preco, peso, quantidade, minimo, tempo,
                    campoValidade.getValue(), lerTemperatura(),
                    comboCategoria.getValue(), checkOrganico.isSelected());
            case BEBIDA -> new Bebida(nome, descricao, preco, peso, quantidade, minimo, tempo,
                    campoValidade.getValue(), lerTemperatura(),
                    Formatador.lerDecimal(campoVolume.getText(), "Volume"), checkAlcoolica.isSelected());
            case ELETRONICO -> new Eletronico(nome, descricao, preco, peso, quantidade, minimo, tempo,
                    comboVoltagem.getValue(), Formatador.lerInteiro(campoGarantia.getText(), "Garantia"));
        };
    }

    private double lerTemperatura() {
        return Formatador.lerDecimal(campoTemperatura.getText(), "Temperatura de conservação");
    }

    /** Preenche o formulário para edição; o tipo fica bloqueado, pois não pode mudar. */
    public void preencher(Produto produto) {
        limpar();
        comboTipo.setValue(produto.getTipo());
        comboTipo.setDisable(true);
        campoNome.setText(produto.getNome());
        campoDescricao.setText(produto.getDescricao());
        campoPreco.setText(String.valueOf(produto.getPrecoUnitario()));
        campoPeso.setText(String.valueOf(produto.getPeso()));
        campoQuantidade.setText(String.valueOf(produto.getQuantidadeEstoque()));
        campoMinimo.setText(String.valueOf(produto.getEstoqueMinimo()));
        campoTempo.setText(String.valueOf(produto.getTempoSeparacao()));
        preencherCamposExclusivos(produto);
    }

    /** O downcast é usado somente para ler os atributos exclusivos de cada tipo. */
    private void preencherCamposExclusivos(Produto produto) {
        if (produto instanceof ProdutoPerecivel perecivel) {
            campoValidade.setValue(perecivel.getDataValidade());
            campoTemperatura.setText(String.valueOf(perecivel.getTemperaturaConservacao()));
        }
        if (produto instanceof Alimento alimento) {
            comboCategoria.setValue(alimento.getCategoria());
            checkOrganico.setSelected(alimento.isOrganico());
        }
        if (produto instanceof Bebida bebida) {
            campoVolume.setText(String.valueOf(bebida.getVolume()));
            checkAlcoolica.setSelected(bebida.isAlcoolica());
        }
        if (produto instanceof Eletronico eletronico) {
            comboVoltagem.setValue(eletronico.getVoltagem());
            campoGarantia.setText(String.valueOf(eletronico.getGarantiaMeses()));
        }
    }

    public void limpar() {
        for (TextField campo : new TextField[]{campoNome, campoDescricao, campoPreco, campoPeso, campoQuantidade,
                campoMinimo, campoTempo, campoTemperatura, campoVolume, campoGarantia}) {
            campo.clear();
        }
        comboTipo.setDisable(false);
        comboTipo.setValue(TipoProduto.ALIMENTO);
        campoValidade.setValue(null);
        comboCategoria.getSelectionModel().selectFirst();
        checkOrganico.setSelected(false);
        checkAlcoolica.setSelected(false);
        comboVoltagem.getSelectionModel().selectFirst();
    }
}
