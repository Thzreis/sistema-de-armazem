package br.cesupa.armazem.modelo;

import java.time.LocalDate;

public class Alimento extends ProdutoPerecivel {

    private static final long serialVersionUID = 1L;
    private static final double PERCENTUAL_MANUSEIO = 0.02;

    private String categoria;
    private boolean organico;

    public Alimento() {
        super();
        setCategoria("Outros");
    }

    public Alimento(String nome, String descricao, double precoUnitario, double peso,
                    int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao,
                    LocalDate dataValidade, double temperaturaConservacao,
                    String categoria, boolean organico) {
        super(nome, descricao, precoUnitario, peso, quantidadeEstoque, estoqueMinimo, tempoSeparacao,
                dataValidade, temperaturaConservacao);
        setCategoria(categoria);
        setOrganico(organico);
    }

    @Override
    public double calcularTaxaManuseio() {
        return getPrecoUnitario() * PERCENTUAL_MANUSEIO;
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes()
                + String.format("%nCategoria: %s | Orgânico: %s", categoria, organico ? "sim" : "não");
    }

    @Override
    public TipoProduto getTipo() {
        return TipoProduto.ALIMENTO;
    }

    @Override
    void atualizarDados(Produto novosDados) {
        super.atualizarDados(novosDados);
        if (novosDados instanceof Alimento alimento) {
            setCategoria(alimento.categoria);
            setOrganico(alimento.organico);
        }
    }

    public String getCategoria() {
        return categoria;
    }

    public final void setCategoria(String categoria) {
        this.categoria = Validador.nome(categoria, "Categoria");
    }

    public boolean isOrganico() {
        return organico;
    }

    public final void setOrganico(boolean organico) {
        this.organico = organico;
    }
}
