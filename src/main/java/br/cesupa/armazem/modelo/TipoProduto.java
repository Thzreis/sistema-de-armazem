package br.cesupa.armazem.modelo;

/** Tipos de produto oferecidos no cadastro. */
public enum TipoProduto {

    ALIMENTO("Alimento"),
    BEBIDA("Bebida"),
    ELETRONICO("Eletrônico");

    private final String descricao;

    TipoProduto(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
