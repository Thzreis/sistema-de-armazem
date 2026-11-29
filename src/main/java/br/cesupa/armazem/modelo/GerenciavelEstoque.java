package br.cesupa.armazem.modelo;

import java.time.LocalDate;
import java.util.List;

/** Contrato de gerenciamento dos produtos de um estoque. */
public interface GerenciavelEstoque {

    void adicionarProduto(Produto produto);

    void atualizarProduto(int codigo, Produto novosDados);

    void removerProduto(int codigo);

    Produto buscarProduto(int codigo);

    List<Produto> buscarProdutos(String nome);

    void reabastecerProduto(int codigo, int quantidade);

    void reabastecerProduto(int codigo, int quantidade, LocalDate novaValidade);

    List<Produto> getProdutos();

    List<Produto> getProdutosDisponiveis();

    List<Produto> getProdutosEmAlerta();
}
