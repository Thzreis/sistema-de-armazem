package br.cesupa.armazem.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pedido de um Cliente em um Armazem (agregação), formado por itens que ele mesmo cria (composição). */
public class Pedido implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Cliente cliente;
    private final Armazem armazem;
    private final List<ItemPedido> itens = new ArrayList<>();
    private StatusPedido status = StatusPedido.ABERTO;
    private LocalDateTime dataFinalizacao;

    public Pedido(Cliente cliente, Armazem armazem) {
        Validador.exigir(cliente != null, "Cliente deve ser informado.");
        Validador.exigir(armazem != null, "Armazém deve ser informado.");
        this.cliente = cliente;
        this.armazem = armazem;
    }

    /** Cria o pedido já com um primeiro item. */
    public Pedido(Cliente cliente, Armazem armazem, Produto produto, int quantidade) {
        this(cliente, armazem);
        adicionarItem(produto, quantidade);
    }

    /** Adiciona o produto ou soma a quantidade ao item existente (RN07). */
    public final void adicionarItem(Produto produto, int quantidade) {
        exigirAberto();
        Validador.exigir(produto != null, "Produto deve ser informado.");
        Validador.positivo(quantidade, "Quantidade do item");
        validarVenda(produto, quantidade);

        ItemPedido existente = buscarItem(produto);
        if (existente == null) {
            itens.add(new ItemPedido(produto, quantidade));
        } else {
            // A comparação evita estouro de int; o próprio item valida a soma com o estoque.
            validarVenda(produto, (long) existente.getQuantidade() + quantidade);
            existente.setQuantidade(existente.getQuantidade() + quantidade);
        }
    }

    public void removerItem(ItemPedido item) {
        exigirAberto();
        itens.remove(item);
    }

    /** Finaliza o pedido e baixa o estoque (RN09). Se houver problema em um item, nada é alterado. */
    public void finalizar() {
        exigirAberto();
        Validador.exigir(!itens.isEmpty(), "O pedido deve ter pelo menos um item.");
        for (ItemPedido item : itens) {
            validarVenda(item.getProduto(), item.getQuantidade());
        }
        for (ItemPedido item : itens) {
            item.fechar();
            item.getProduto().baixarEstoque(item.getQuantidade());
        }
        status = StatusPedido.FINALIZADO;
        dataFinalizacao = LocalDateTime.now();
    }

    private void validarVenda(Produto produto, long quantidade) {
        String nome = produto.getNome();
        Validador.exigir(armazem.contem(produto), "\"" + nome + "\" não faz parte deste armazém.");
        Validador.exigir(!produto.isVencido(), "\"" + nome + "\" está vencido.");
        Validador.exigir(quantidade <= produto.getQuantidadeEstoque(), String.format(
                "Estoque insuficiente de \"%s\": pedido de %d, mas há %d disponível(is).",
                nome, quantidade, produto.getQuantidadeEstoque()));
    }

    private void exigirAberto() {
        Validador.exigir(status == StatusPedido.ABERTO, "O pedido já foi finalizado e não pode ser alterado.");
    }

    private ItemPedido buscarItem(Produto produto) {
        for (ItemPedido item : itens) {
            if (item.getProduto() == produto) {
                return item;
            }
        }
        return null;
    }

    public double calcularTotal() {
        double total = 0;
        for (ItemPedido item : itens) {
            total += item.calcularValor();
        }
        return total;
    }

    /** Tempo estimado de espera, em minutos (RN08). */
    public int calcularTempoEspera() {
        int tempo = 0;
        for (ItemPedido item : itens) {
            tempo += item.calcularTempoSeparacao();
        }
        return tempo;
    }

    /** Instruções dos itens frágeis, obtidas apenas pela interface Fragil. */
    public List<String> listarInstrucoesManuseio() {
        List<String> instrucoes = new ArrayList<>();
        for (ItemPedido item : itens) {
            if (item.getProduto() instanceof Fragil fragil) {
                instrucoes.add(item.getNomeProduto() + ": " + fragil.getInstrucoesManuseio());
            }
        }
        return instrucoes;
    }

    public boolean isVazio() {
        return itens.isEmpty();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Armazem getArmazem() {
        return armazem;
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public StatusPedido getStatus() {
        return status;
    }

    public LocalDateTime getDataFinalizacao() {
        return dataFinalizacao;
    }
}
