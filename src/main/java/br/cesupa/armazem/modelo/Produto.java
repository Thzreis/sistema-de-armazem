package br.cesupa.armazem.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Superclasse de todos os produtos armazenados. */
public abstract class Produto implements Serializable {

    private static final long serialVersionUID = 1L;

    private int codigo;
    private String nome;
    private String descricao;
    private double precoUnitario;
    private double peso;
    private int quantidadeEstoque;
    private int estoqueMinimo;
    private int tempoSeparacao;

    /** Cria um produto com valores iniciais válidos, a serem ajustados pelos métodos set. */
    protected Produto() {
        this("Novo produto", "", 1.0, 1.0, 0, 0, 1);
    }

    protected Produto(String nome, String descricao, double precoUnitario, double peso,
                      int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao) {
        setNome(nome);
        setDescricao(descricao);
        setPrecoUnitario(precoUnitario);
        setPeso(peso);
        setQuantidadeEstoque(quantidadeEstoque);
        setEstoqueMinimo(estoqueMinimo);
        setTempoSeparacao(tempoSeparacao);
    }

    /** Taxa de manuseio por unidade (RN05). */
    public abstract double calcularTaxaManuseio();

    /** Texto com todos os dados do produto, incluindo os específicos de cada tipo. */
    public abstract String exibirDetalhes();

    public abstract TipoProduto getTipo();

    /** Parte dos detalhes comum a todos os produtos, reaproveitada pelas subclasses. */
    protected String descreverDadosComuns() {
        return String.format("%s #%d - %s%nDescrição: %s%nPreço: R$ %.2f | Peso: %.2f kg%n"
                        + "Estoque: %d (mínimo %d) | Separação: %d min/un.%nTaxa de manuseio: R$ %.2f/un.",
                getTipo(), codigo, nome, descricao, precoUnitario, peso,
                quantidadeEstoque, estoqueMinimo, tempoSeparacao, calcularTaxaManuseio());
    }

    /** Registra a entrada de novas unidades. */
    public void reabastecer(int quantidade) {
        Validador.positivo(quantidade, "Quantidade do reabastecimento");
        Validador.exigir(quantidade <= Integer.MAX_VALUE - quantidadeEstoque,
                "Quantidade do reabastecimento é grande demais.");
        quantidadeEstoque += quantidade;
    }

    /** Retira unidades do estoque; usado na finalização do pedido. */
    void baixarEstoque(int quantidade) {
        Validador.positivo(quantidade, "Quantidade da baixa");
        Validador.exigir(quantidade <= quantidadeEstoque, "Estoque insuficiente de \"" + nome + "\".");
        quantidadeEstoque -= quantidade;
    }

    /** Copia os dados de outro produto do mesmo tipo, preservando o código. */
    void atualizarDados(Produto novosDados) {
        Validador.exigir(getTipo() == novosDados.getTipo(), "O tipo do produto não pode ser alterado.");
        setNome(novosDados.nome);
        setDescricao(novosDados.descricao);
        setPrecoUnitario(novosDados.precoUnitario);
        setPeso(novosDados.peso);
        setQuantidadeEstoque(novosDados.quantidadeEstoque);
        setEstoqueMinimo(novosDados.estoqueMinimo);
        setTempoSeparacao(novosDados.tempoSeparacao);
    }

    public double calcularPesoTotal() {
        return peso * quantidadeEstoque;
    }

    public boolean isEstoqueBaixo() {
        return quantidadeEstoque <= estoqueMinimo;
    }

    /** Produtos comuns não vencem; os perecíveis sobrescrevem este método. */
    public boolean isVencido() {
        return false;
    }

    public boolean isDisponivel() {
        return quantidadeEstoque > 0 && !isVencido();
    }

    /** Alertas do produto (RN04); a lista fica vazia quando não há problema. */
    public List<String> getAlertas() {
        List<String> alertas = new ArrayList<>();
        if (isVencido()) {
            alertas.add("Vencido");
        }
        if (isEstoqueBaixo()) {
            alertas.add("Estoque baixo");
        }
        return alertas;
    }

    public int getCodigo() {
        return codigo;
    }

    /** Restrito ao pacote: somente o Armazem gera códigos (RN02). */
    void setCodigo(int codigo) {
        this.codigo = Validador.positivo(codigo, "Código");
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        this.nome = Validador.nome(nome, "Nome do produto");
    }

    public String getDescricao() {
        return descricao;
    }

    public final void setDescricao(String descricao) {
        this.descricao = descricao == null ? "" : descricao.trim();
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public final void setPrecoUnitario(double precoUnitario) {
        this.precoUnitario = Validador.positivo(precoUnitario, "Preço unitário");
    }

    public double getPeso() {
        return peso;
    }

    public final void setPeso(double peso) {
        this.peso = Validador.positivo(peso, "Peso");
    }

    public int getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public final void setQuantidadeEstoque(int quantidadeEstoque) {
        this.quantidadeEstoque = Validador.naoNegativo(quantidadeEstoque, "Quantidade em estoque");
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public final void setEstoqueMinimo(int estoqueMinimo) {
        this.estoqueMinimo = Validador.naoNegativo(estoqueMinimo, "Estoque mínimo");
    }

    public int getTempoSeparacao() {
        return tempoSeparacao;
    }

    public final void setTempoSeparacao(int tempoSeparacao) {
        this.tempoSeparacao = Validador.positivo(tempoSeparacao, "Tempo de separação");
    }

    @Override
    public String toString() {
        return nome;
    }
}
