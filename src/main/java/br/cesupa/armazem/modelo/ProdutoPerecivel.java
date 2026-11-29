package br.cesupa.armazem.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Nível intermediário da hierarquia: produtos com validade e temperatura de conservação. */
public abstract class ProdutoPerecivel extends Produto {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private LocalDate dataValidade;
    private double temperaturaConservacao;

    protected ProdutoPerecivel() {
        super();
        setDataValidade(LocalDate.now().plusMonths(1));
        setTemperaturaConservacao(20.0);
    }

    protected ProdutoPerecivel(String nome, String descricao, double precoUnitario, double peso,
                               int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao,
                               LocalDate dataValidade, double temperaturaConservacao) {
        super(nome, descricao, precoUnitario, peso, quantidadeEstoque, estoqueMinimo, tempoSeparacao);
        setDataValidade(dataValidade);
        setTemperaturaConservacao(temperaturaConservacao);
    }

    @Override
    public String exibirDetalhes() {
        return descreverDadosComuns() + String.format("%nValidade: %s | Conservação: %.1f °C",
                dataValidade.format(FORMATO_DATA), temperaturaConservacao);
    }

    /** Sem a validade do novo lote, só é possível reabastecer um produto ainda não vencido. */
    @Override
    public void reabastecer(int quantidade) {
        Validador.exigir(!isVencido(), "Produto vencido: informe a validade do novo lote.");
        super.reabastecer(quantidade);
    }

    /** Sobrecarga: registra também a validade do novo lote, que passa a valer para o produto. */
    public void reabastecer(int quantidade, LocalDate novaValidade) {
        validarData(novaValidade);
        super.reabastecer(quantidade);
        setDataValidade(novaValidade);
    }

    @Override
    void atualizarDados(Produto novosDados) {
        super.atualizarDados(novosDados);
        if (novosDados instanceof ProdutoPerecivel perecivel) {
            setDataValidade(perecivel.dataValidade);
            setTemperaturaConservacao(perecivel.temperaturaConservacao);
        }
    }

    @Override
    public boolean isVencido() {
        return dataValidade.isBefore(LocalDate.now());
    }

    private static void validarData(LocalDate data) {
        Validador.exigir(data != null, "Data de validade deve ser informada.");
        Validador.exigir(!data.isBefore(LocalDate.now()), "Data de validade não pode estar no passado.");
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public final void setDataValidade(LocalDate dataValidade) {
        validarData(dataValidade);
        this.dataValidade = dataValidade;
    }

    public double getTemperaturaConservacao() {
        return temperaturaConservacao;
    }

    public final void setTemperaturaConservacao(double temperaturaConservacao) {
        Validador.exigir(Double.isFinite(temperaturaConservacao), "Temperatura de conservação inválida.");
        this.temperaturaConservacao = temperaturaConservacao;
    }
}
