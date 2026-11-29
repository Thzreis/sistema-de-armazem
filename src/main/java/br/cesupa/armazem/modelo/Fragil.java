package br.cesupa.armazem.modelo;

/** Contrato dos produtos que exigem embalagem especial (RN06). */
public interface Fragil {

    /** Valor padrão, por unidade, da embalagem especial. */
    double TAXA_EMBALAGEM_PADRAO = 4.00;

    double getTaxaEmbalagemEspecial();

    String getInstrucoesManuseio();
}
