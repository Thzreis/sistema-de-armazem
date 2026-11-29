package br.cesupa.armazem.modelo;

/** Contrato para salvar e carregar os dados, independente da forma de gravação. */
public interface Persistivel {

    void salvar(DadosSistema dados);

    /** Retorna os dados gravados ou um conjunto vazio na primeira execução. */
    DadosSistema carregar();
}
