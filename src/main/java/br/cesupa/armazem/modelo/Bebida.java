package br.cesupa.armazem.modelo;

import java.time.LocalDate;

public class Bebida extends ProdutoPerecivel implements Fragil {

    private static final long serialVersionUID = 1L;
    private static final double PERCENTUAL_MANUSEIO = 0.03;

    private double volume;
    private boolean alcoolica;

    public Bebida() {
        super();
        setVolume(1000);
    }

    public Bebida(String nome, String descricao, double precoUnitario, double peso,
                  int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao,
                  LocalDate dataValidade, double temperaturaConservacao,
                  double volume, boolean alcoolica) {
        super(nome, descricao, precoUnitario, peso, quantidadeEstoque, estoqueMinimo, tempoSeparacao,
                dataValidade, temperaturaConservacao);
        setVolume(volume);
        setAlcoolica(alcoolica);
    }

    @Override
    public double calcularTaxaManuseio() {
        return getPrecoUnitario() * PERCENTUAL_MANUSEIO;
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes()
                + String.format("%nVolume: %.0f ml | Alcoólica: %s%nManuseio: %s",
                volume, alcoolica ? "sim" : "não", getInstrucoesManuseio());
    }

    @Override
    public TipoProduto getTipo() {
        return TipoProduto.BEBIDA;
    }

    @Override
    public double getTaxaEmbalagemEspecial() {
        return TAXA_EMBALAGEM_PADRAO;
    }

    @Override
    public String getInstrucoesManuseio() {
        return "Manter na vertical e evitar impactos.";
    }

    @Override
    void atualizarDados(Produto novosDados) {
        super.atualizarDados(novosDados);
        if (novosDados instanceof Bebida bebida) {
            setVolume(bebida.volume);
            setAlcoolica(bebida.alcoolica);
        }
    }

    public double getVolume() {
        return volume;
    }

    public final void setVolume(double volume) {
        this.volume = Validador.positivo(volume, "Volume");
    }

    public boolean isAlcoolica() {
        return alcoolica;
    }

    public final void setAlcoolica(boolean alcoolica) {
        this.alcoolica = alcoolica;
    }
}
