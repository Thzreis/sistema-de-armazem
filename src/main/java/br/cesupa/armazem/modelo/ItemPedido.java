package br.cesupa.armazem.modelo;

import java.io.Serializable;

/** Item de um pedido; é criado somente pelo Pedido (composição) e referencia um Produto (agregação). */
public class ItemPedido implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Produto produto;
    private int quantidade;

    // Valores guardados na finalização, para que edições no produto não mudem pedidos antigos.
    private boolean fechado;
    private String nomeFechado;
    private double precoFechado;
    private double manuseioFechado;
    private double embalagemFechada;
    private int tempoSeparacaoFechado;

    ItemPedido(Produto produto) {
        this(produto, 1);
    }

    ItemPedido(Produto produto, int quantidade) {
        Validador.exigir(produto != null, "Produto deve ser informado.");
        this.produto = produto;
        setQuantidade(quantidade);
    }

    /** Guarda os valores atuais do produto quando o pedido é finalizado. */
    void fechar() {
        nomeFechado = getNomeProduto();
        precoFechado = getPrecoUnitario();
        manuseioFechado = getTaxaManuseio();
        embalagemFechada = getTaxaEmbalagem();
        tempoSeparacaoFechado = getTempoSeparacao();
        fechado = true;
    }

    /** Valor do item (RN07). */
    public double calcularValor() {
        return (getPrecoUnitario() + getTaxaManuseio() + getTaxaEmbalagem()) * quantidade;
    }

    public int calcularTempoSeparacao() {
        return getTempoSeparacao() * quantidade;
    }

    public String getNomeProduto() {
        return fechado ? nomeFechado : produto.getNome();
    }

    public double getPrecoUnitario() {
        return fechado ? precoFechado : produto.getPrecoUnitario();
    }

    public double getTaxaManuseio() {
        return fechado ? manuseioFechado : produto.calcularTaxaManuseio();
    }

    /** Taxa por unidade; apenas produtos que implementam Fragil a possuem (RN06). */
    public double getTaxaEmbalagem() {
        if (fechado) {
            return embalagemFechada;
        }
        return produto instanceof Fragil fragil ? fragil.getTaxaEmbalagemEspecial() : 0;
    }

    private int getTempoSeparacao() {
        return fechado ? tempoSeparacaoFechado : produto.getTempoSeparacao();
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    /** Restrito ao pacote: somente o Pedido altera a quantidade. */
    final void setQuantidade(int quantidade) {
        Validador.positivo(quantidade, "Quantidade do item");
        Validador.exigir(quantidade <= produto.getQuantidadeEstoque(), String.format(
                "Estoque insuficiente de \"%s\": há %d unidade(s) disponível(is).",
                produto.getNome(), produto.getQuantidadeEstoque()));
        this.quantidade = quantidade;
    }
}
