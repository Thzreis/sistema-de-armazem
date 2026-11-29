package br.cesupa.armazem.controller;

import br.cesupa.armazem.excecao.RegraNegocioException;
import br.cesupa.armazem.modelo.Armazem;
import br.cesupa.armazem.modelo.Cliente;
import br.cesupa.armazem.modelo.ItemPedido;
import br.cesupa.armazem.modelo.Pedido;
import br.cesupa.armazem.modelo.Produto;
import br.cesupa.armazem.modelo.Usuario;
import br.cesupa.armazem.util.Alertas;
import br.cesupa.armazem.util.Formatador;
import br.cesupa.armazem.util.Tabelas;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class ClienteController extends ControllerBase {

    @FXML private Label rotuloUsuario;
    @FXML private Label rotuloArmazem;
    @FXML private ListView<Armazem> listaArmazens;

    @FXML private TableView<Produto> tabelaProdutos;
    @FXML private TableColumn<Produto, String> colunaTipo;
    @FXML private TableColumn<Produto, String> colunaNome;
    @FXML private TableColumn<Produto, String> colunaPreco;
    @FXML private TableColumn<Produto, String> colunaEstoque;
    @FXML private TextArea areaDetalhes;
    @FXML private TextField campoQuantidade;

    @FXML private TableView<ItemPedido> tabelaItens;
    @FXML private TableColumn<ItemPedido, String> colunaItem;
    @FXML private TableColumn<ItemPedido, String> colunaQuantidade;
    @FXML private TableColumn<ItemPedido, String> colunaManuseio;
    @FXML private TableColumn<ItemPedido, String> colunaEmbalagem;
    @FXML private TableColumn<ItemPedido, String> colunaValor;
    @FXML private Label rotuloTotal;
    @FXML private Label rotuloTempo;
    @FXML private Label rotuloInstrucoes;

    @FXML private TableView<Pedido> tabelaPedidos;
    @FXML private TableColumn<Pedido, String> colunaData;
    @FXML private TableColumn<Pedido, String> colunaArmazem;
    @FXML private TableColumn<Pedido, String> colunaItens;
    @FXML private TableColumn<Pedido, String> colunaStatus;
    @FXML private TableColumn<Pedido, String> colunaTotal;

    private Cliente cliente;
    private Pedido pedido;

    @Override
    protected void aoAbrir(Usuario usuario) {
        cliente = (Cliente) usuario;
        rotuloUsuario.setText("Cliente: " + cliente.getNome());
        configurarTabelas();
        listaArmazens.getItems().setAll(getSistema().getArmazens());
        atualizarTela();
    }

    private void configurarTabelas() {
        Tabelas.configurar(colunaTipo, p -> p.getTipo().toString());
        Tabelas.configurar(colunaNome, Produto::getNome);
        Tabelas.configurar(colunaPreco, p -> Formatador.moeda(p.getPrecoUnitario()));
        Tabelas.configurar(colunaEstoque, p -> String.valueOf(p.getQuantidadeEstoque()));
        tabelaProdutos.getSelectionModel().selectedItemProperty().addListener(
                (observavel, anterior, p) -> areaDetalhes.setText(p == null ? "" : p.exibirDetalhes()));

        Tabelas.configurar(colunaItem, ItemPedido::getNomeProduto);
        Tabelas.configurar(colunaQuantidade, i -> String.valueOf(i.getQuantidade()));
        Tabelas.configurar(colunaManuseio, i -> Formatador.moeda(i.getTaxaManuseio()));
        Tabelas.configurar(colunaEmbalagem, i -> Formatador.moeda(i.getTaxaEmbalagem()));
        Tabelas.configurar(colunaValor, i -> Formatador.moeda(i.calcularValor()));

        Tabelas.configurar(colunaData, p -> p.getDataFinalizacao().format(Formatador.DATA_HORA));
        Tabelas.configurar(colunaArmazem, p -> p.getArmazem().getNome());
        Tabelas.configurar(colunaItens, p -> String.valueOf(p.getItens().size()));
        Tabelas.configurar(colunaStatus, p -> p.getStatus().toString());
        Tabelas.configurar(colunaTotal, p -> Formatador.moeda(p.calcularTotal()));
    }

    @FXML
    private void abrirArmazem() {
        executar(() -> {
            Armazem armazem = listaArmazens.getSelectionModel().getSelectedItem();
            if (armazem == null) {
                throw new RegraNegocioException("Selecione um armazém na lista.");
            }
            if (confirmarDescarte()) {
                pedido = new Pedido(cliente, armazem);
                atualizarTela();
            }
        });
    }

    @FXML
    private void adicionarItem() {
        executar(() -> {
            Produto produto = tabelaProdutos.getSelectionModel().getSelectedItem();
            if (produto == null) {
                throw new RegraNegocioException("Selecione um produto na tabela.");
            }
            pedido.adicionarItem(produto, Formatador.lerInteiro(campoQuantidade.getText(), "Quantidade"));
            campoQuantidade.setText("1");
            atualizarTela();
        });
    }

    @FXML
    private void removerItem() {
        executar(() -> {
            ItemPedido item = tabelaItens.getSelectionModel().getSelectedItem();
            if (item == null) {
                throw new RegraNegocioException("Selecione um item do pedido.");
            }
            pedido.removerItem(item);
            atualizarTela();
        });
    }

    @FXML
    private void finalizarPedido() {
        executar(() -> {
            if (pedido == null) {
                throw new RegraNegocioException("Abra um armazém e adicione produtos ao pedido.");
            }
            if (!pedido.isVazio() && !Alertas.confirmar("Finalizar o pedido no valor de "
                    + Formatador.moeda(pedido.calcularTotal()) + "?")) {
                return;
            }
            getSistema().finalizarPedido(pedido);
            Pedido finalizado = pedido;
            pedido = new Pedido(cliente, finalizado.getArmazem());
            atualizarTela();
            getSistema().salvar();
            Alertas.informacao("Pedido finalizado! Tempo estimado de espera: "
                    + finalizado.calcularTempoEspera() + " minutos.");
        });
    }

    @FXML
    private void sair() {
        if (confirmarDescarte()) {
            getNavegador().abrirLogin();
        }
    }

    private boolean confirmarDescarte() {
        return pedido == null || pedido.isVazio()
                || Alertas.confirmar("O pedido em andamento será descartado. Deseja continuar?");
    }

    private void atualizarTela() {
        tabelaPedidos.getItems().setAll(getSistema().listarPedidos(cliente));
        if (pedido == null) {
            return;
        }
        rotuloArmazem.setText("Produtos de " + pedido.getArmazem().getNome());
        tabelaProdutos.getItems().setAll(pedido.getArmazem().getProdutosDisponiveis());
        tabelaItens.getItems().setAll(pedido.getItens());
        tabelaItens.refresh();
        rotuloTotal.setText("Total: " + Formatador.moeda(pedido.calcularTotal()));
        rotuloTempo.setText("Tempo estimado de espera: " + pedido.calcularTempoEspera() + " minutos");
        rotuloInstrucoes.setText(String.join("\n", pedido.listarInstrucoesManuseio()));
    }
}
