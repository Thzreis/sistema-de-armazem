package br.cesupa.armazem.controller;

import br.cesupa.armazem.excecao.RegraNegocioException;
import br.cesupa.armazem.modelo.Armazem;
import br.cesupa.armazem.modelo.GerenciavelEstoque;
import br.cesupa.armazem.modelo.GerenteArmazem;
import br.cesupa.armazem.modelo.Produto;
import br.cesupa.armazem.modelo.ProdutoPerecivel;
import br.cesupa.armazem.modelo.Usuario;
import br.cesupa.armazem.util.Alertas;
import br.cesupa.armazem.util.Formatador;
import br.cesupa.armazem.util.Tabelas;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class GerenteController extends ControllerBase {

    private static final PseudoClass VENCIDO = PseudoClass.getPseudoClass("vencido");
    private static final PseudoClass ESTOQUE_BAIXO = PseudoClass.getPseudoClass("estoque-baixo");

    @FXML private Label rotuloUsuario;
    @FXML private Label rotuloCapacidade;
    @FXML private Label rotuloAlertas;
    @FXML private TabPane abas;
    @FXML private Tab abaProdutos;

    @FXML private TextField campoNome;
    @FXML private TextField campoRua;
    @FXML private TextField campoNumero;
    @FXML private TextField campoCidade;
    @FXML private TextField campoCapacidade;

    @FXML private TextField campoBusca;
    @FXML private CheckBox checkSomenteAlertas;
    @FXML private TableView<Produto> tabelaProdutos;
    @FXML private TableColumn<Produto, String> colunaCodigo;
    @FXML private TableColumn<Produto, String> colunaTipo;
    @FXML private TableColumn<Produto, String> colunaNome;
    @FXML private TableColumn<Produto, String> colunaPreco;
    @FXML private TableColumn<Produto, String> colunaEstoque;
    @FXML private TableColumn<Produto, String> colunaMinimo;
    @FXML private TableColumn<Produto, String> colunaValidade;
    @FXML private TableColumn<Produto, String> colunaAlertas;
    @FXML private TextArea areaDetalhes;

    @FXML private TextField campoReabastecer;
    @FXML private DatePicker campoNovaValidade;
    @FXML private Button botaoConfirmar;
    @FXML private FormularioProdutoController formularioController;

    private GerenteArmazem gerente;
    private Produto produtoEmEdicao;

    @Override
    protected void aoAbrir(Usuario usuario) {
        gerente = (GerenteArmazem) usuario;
        rotuloUsuario.setText("Gerente: " + gerente.getNome());
        configurarTabela();
        campoBusca.textProperty().addListener((observavel, anterior, texto) -> atualizarTabela());
        if (gerente.possuiArmazem()) {
            preencherArmazem(gerente.getArmazem());
        }
        atualizarTela();
        if (gerente.possuiArmazem()) {
            abas.getSelectionModel().select(abaProdutos);
        }
    }

    private void configurarTabela() {
        Tabelas.configurar(colunaCodigo, p -> String.valueOf(p.getCodigo()));
        Tabelas.configurar(colunaTipo, p -> p.getTipo().toString());
        Tabelas.configurar(colunaNome, Produto::getNome);
        Tabelas.configurar(colunaPreco, p -> Formatador.moeda(p.getPrecoUnitario()));
        Tabelas.configurar(colunaEstoque, p -> String.valueOf(p.getQuantidadeEstoque()));
        Tabelas.configurar(colunaMinimo, p -> String.valueOf(p.getEstoqueMinimo()));
        Tabelas.configurar(colunaValidade, this::textoValidade);
        Tabelas.configurar(colunaAlertas, p -> String.join(", ", p.getAlertas()));
        tabelaProdutos.setRowFactory(tabela -> new LinhaProduto());
        tabelaProdutos.getSelectionModel().selectedItemProperty()
                .addListener((observavel, anterior, produto) -> mostrarSelecionado(produto));
    }

    private String textoValidade(Produto produto) {
        // Somente os perecíveis possuem validade.
        return produto instanceof ProdutoPerecivel perecivel
                ? perecivel.getDataValidade().format(Formatador.DATA) : "-";
    }

    private void mostrarSelecionado(Produto produto) {
        areaDetalhes.setText(produto == null ? "" : produto.exibirDetalhes());
        campoNovaValidade.setDisable(!(produto instanceof ProdutoPerecivel));
        campoNovaValidade.setValue(null);
    }

    private void preencherArmazem(Armazem armazem) {
        campoNome.setText(armazem.getNome());
        campoRua.setText(armazem.getEndereco().getRua());
        campoNumero.setText(armazem.getEndereco().getNumero());
        campoCidade.setText(armazem.getEndereco().getCidade());
        campoCapacidade.setText(String.valueOf(armazem.getCapacidadeMaxima()));
    }

    @FXML
    private void salvarArmazem() {
        executar(() -> {
            getSistema().salvarArmazem(gerente, campoNome.getText(), campoRua.getText(), campoNumero.getText(),
                    campoCidade.getText(), Formatador.lerDecimal(campoCapacidade.getText(), "Capacidade máxima"));
            atualizarTela();
            Alertas.informacao("Dados do armazém registrados.");
        });
    }

    @FXML
    private void confirmarProduto() {
        executar(() -> {
            Produto dados = formularioController.criarProduto();
            if (produtoEmEdicao == null) {
                estoque().adicionarProduto(dados);
            } else {
                estoque().atualizarProduto(produtoEmEdicao.getCodigo(), dados);
            }
            concluirAlteracao();
            cancelarEdicao();
        });
    }

    @FXML
    private void editarProduto() {
        executar(() -> {
            produtoEmEdicao = produtoSelecionado();
            formularioController.preencher(produtoEmEdicao);
            botaoConfirmar.setText("Atualizar produto");
        });
    }

    @FXML
    private void cancelarEdicao() {
        produtoEmEdicao = null;
        formularioController.limpar();
        botaoConfirmar.setText("Adicionar produto");
    }

    @FXML
    private void removerProduto() {
        executar(() -> {
            Produto produto = produtoSelecionado();
            if (Alertas.confirmar("Remover o produto \"" + produto.getNome() + "\"?")) {
                estoque().removerProduto(produto.getCodigo());
                if (produto == produtoEmEdicao) {
                    cancelarEdicao();
                }
                concluirAlteracao();
            }
        });
    }

    @FXML
    private void reabastecerProduto() {
        executar(() -> {
            int codigo = produtoSelecionado().getCodigo();
            int quantidade = Formatador.lerInteiro(campoReabastecer.getText(), "Quantidade do reabastecimento");
            if (campoNovaValidade.getValue() == null) {
                estoque().reabastecerProduto(codigo, quantidade);
            } else {
                estoque().reabastecerProduto(codigo, quantidade, campoNovaValidade.getValue());
            }
            campoReabastecer.clear();
            campoNovaValidade.setValue(null);
            // A edição em andamento mostraria a quantidade antiga e a restauraria ao confirmar.
            if (produtoEmEdicao != null) {
                cancelarEdicao();
            }
            concluirAlteracao();
        });
    }

    @FXML
    private void salvarAlteracoes() {
        executar(() -> {
            getSistema().salvar();
            Alertas.informacao("Alterações salvas com sucesso!");
        });
    }

    @FXML
    private void sair() {
        getNavegador().abrirLogin();
    }

    @FXML
    private void atualizarTabela() {
        if (!gerente.possuiArmazem()) {
            return;
        }
        tabelaProdutos.getItems().setAll(estoque().buscarProdutos(campoBusca.getText()));
        if (checkSomenteAlertas.isSelected()) {
            tabelaProdutos.getItems().retainAll(estoque().getProdutosEmAlerta());
        }
        tabelaProdutos.refresh();
    }

    private void concluirAlteracao() {
        getSistema().registrarAlteracao();
        atualizarTela();
    }

    private void atualizarTela() {
        abaProdutos.setDisable(!gerente.possuiArmazem());
        if (!gerente.possuiArmazem()) {
            rotuloCapacidade.setText("Cadastre o armazém para começar.");
            return;
        }
        Armazem armazem = gerente.getArmazem();
        rotuloCapacidade.setText("Ocupado: " + Formatador.peso(armazem.calcularPesoOcupado())
                + " | Disponível: " + Formatador.peso(armazem.getEspacoDisponivel()));
        rotuloAlertas.setText("Produtos em alerta: " + estoque().getProdutosEmAlerta().size());
        atualizarTabela();
    }

    /** O controlador depende apenas do contrato de estoque, não da classe Armazem. */
    private GerenciavelEstoque estoque() {
        return gerente.getArmazem();
    }

    private Produto produtoSelecionado() {
        Produto produto = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (produto == null) {
            throw new RegraNegocioException("Selecione um produto na tabela.");
        }
        return produto;
    }

    /** Linha que destaca produtos vencidos ou com estoque baixo (cores definidas no CSS). */
    private static class LinhaProduto extends TableRow<Produto> {
        @Override
        protected void updateItem(Produto produto, boolean vazia) {
            super.updateItem(produto, vazia);
            boolean preenchida = !vazia && produto != null;
            pseudoClassStateChanged(VENCIDO, preenchida && produto.isVencido());
            pseudoClassStateChanged(ESTOQUE_BAIXO,
                    preenchida && produto.isEstoqueBaixo() && !produto.isVencido());
        }
    }
}
