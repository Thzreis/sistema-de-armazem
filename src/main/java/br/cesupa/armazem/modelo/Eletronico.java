package br.cesupa.armazem.modelo;

public class Eletronico extends Produto implements Fragil {

    private static final long serialVersionUID = 1L;
    private static final double PERCENTUAL_MANUSEIO = 0.05;
    private static final int GARANTIA_MAXIMA = 60;

    private int voltagem;
    private int garantiaMeses;

    public Eletronico() {
        super();
        setVoltagem(110);
        setGarantiaMeses(12);
    }

    public Eletronico(String nome, String descricao, double precoUnitario, double peso,
                      int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao,
                      int voltagem, int garantiaMeses) {
        super(nome, descricao, precoUnitario, peso, quantidadeEstoque, estoqueMinimo, tempoSeparacao);
        setVoltagem(voltagem);
        setGarantiaMeses(garantiaMeses);
    }

    @Override
    public double calcularTaxaManuseio() {
        return getPrecoUnitario() * PERCENTUAL_MANUSEIO;
    }

    @Override
    public String exibirDetalhes() {
        return descreverDadosComuns()
                + String.format("%nVoltagem: %d V | Garantia: %d meses%nManuseio: %s",
                voltagem, garantiaMeses, getInstrucoesManuseio());
    }

    @Override
    public TipoProduto getTipo() {
        return TipoProduto.ELETRONICO;
    }

    @Override
    public double getTaxaEmbalagemEspecial() {
        return TAXA_EMBALAGEM_PADRAO;
    }

    @Override
    public String getInstrucoesManuseio() {
        return "Proteger de impactos e umidade.";
    }

    @Override
    void atualizarDados(Produto novosDados) {
        super.atualizarDados(novosDados);
        if (novosDados instanceof Eletronico eletronico) {
            setVoltagem(eletronico.voltagem);
            setGarantiaMeses(eletronico.garantiaMeses);
        }
    }

    public int getVoltagem() {
        return voltagem;
    }

    public final void setVoltagem(int voltagem) {
        Validador.exigir(voltagem == 110 || voltagem == 220, "Voltagem deve ser 110 ou 220.");
        this.voltagem = voltagem;
    }

    public int getGarantiaMeses() {
        return garantiaMeses;
    }

    public final void setGarantiaMeses(int garantiaMeses) {
        Validador.exigir(garantiaMeses >= 0 && garantiaMeses <= GARANTIA_MAXIMA,
                "Garantia deve estar entre 0 e " + GARANTIA_MAXIMA + " meses.");
        this.garantiaMeses = garantiaMeses;
    }
}
