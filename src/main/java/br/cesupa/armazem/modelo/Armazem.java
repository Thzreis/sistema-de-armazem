package br.cesupa.armazem.modelo;

import br.cesupa.armazem.excecao.RegraNegocioException;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Armazém: contém um Endereco (composição) e reúne produtos (agregação). */
public class Armazem implements GerenciavelEstoque, Serializable {

    private static final long serialVersionUID = 1L;

    /** Folga para erros de arredondamento na comparação de pesos em ponto flutuante. */
    private static final double TOLERANCIA_KG = 1e-6;

    private String nome;
    private final Endereco endereco;
    private double capacidadeMaxima;
    private final List<Produto> produtos = new ArrayList<>();
    private int proximoCodigo = 1;

    public Armazem() {
        this.endereco = new Endereco();
        setNome("Novo armazém");
        setCapacidadeMaxima(1000);
    }

    public Armazem(String nome, String rua, String numero, String cidade, double capacidadeMaxima) {
        this.endereco = new Endereco(rua, numero, cidade);
        setNome(nome);
        setCapacidadeMaxima(capacidadeMaxima);
    }

    /** Atualiza todos os dados de uma vez; se algum for inválido, nada é alterado. */
    public void atualizarDados(String nome, String rua, String numero, String cidade, double capacidadeMaxima) {
        Armazem validado = new Armazem(nome, rua, numero, cidade, capacidadeMaxima);
        setCapacidadeMaxima(validado.capacidadeMaxima);
        setNome(validado.nome);
        endereco.setRua(validado.endereco.getRua());
        endereco.setNumero(validado.endereco.getNumero());
        endereco.setCidade(validado.endereco.getCidade());
    }

    @Override
    public void adicionarProduto(Produto produto) {
        Validador.exigir(produto != null, "Produto deve ser informado.");
        Validador.exigir(!contem(produto), "Produto já cadastrado neste armazém.");
        Validador.exigir(!produto.isVencido(), "Não é possível cadastrar um produto vencido.");
        validarCapacidade(produto.calcularPesoTotal(), getEspacoDisponivel());
        produto.setCodigo(proximoCodigo++);
        produtos.add(produto);
    }

    @Override
    public void atualizarProduto(int codigo, Produto novosDados) {
        Produto atual = buscarProduto(codigo);
        // O espaço que o produto já ocupa é liberado antes de conferir o novo peso.
        validarCapacidade(novosDados.calcularPesoTotal(), getEspacoDisponivel() + atual.calcularPesoTotal());
        atual.atualizarDados(novosDados);
    }

    @Override
    public void removerProduto(int codigo) {
        produtos.remove(buscarProduto(codigo));
    }

    @Override
    public Produto buscarProduto(int codigo) {
        for (Produto produto : produtos) {
            if (produto.getCodigo() == codigo) {
                return produto;
            }
        }
        throw new RegraNegocioException("Produto de código " + codigo + " não encontrado.");
    }

    @Override
    public List<Produto> buscarProdutos(String nome) {
        String termo = nome == null ? "" : nome.trim().toLowerCase();
        List<Produto> encontrados = new ArrayList<>();
        for (Produto produto : produtos) {
            if (produto.getNome().toLowerCase().contains(termo)) {
                encontrados.add(produto);
            }
        }
        return encontrados;
    }

    @Override
    public void reabastecerProduto(int codigo, int quantidade) {
        Produto produto = buscarProduto(codigo);
        validarReabastecimento(produto, quantidade);
        produto.reabastecer(quantidade);
    }

    @Override
    public void reabastecerProduto(int codigo, int quantidade, LocalDate novaValidade) {
        Produto produto = buscarProduto(codigo);
        validarReabastecimento(produto, quantidade);
        // A validade do lote é um recurso exclusivo dos perecíveis.
        if (produto instanceof ProdutoPerecivel perecivel) {
            perecivel.reabastecer(quantidade, novaValidade);
        } else {
            throw new RegraNegocioException("Somente produtos perecíveis possuem validade.");
        }
    }

    private void validarReabastecimento(Produto produto, int quantidade) {
        Validador.positivo(quantidade, "Quantidade do reabastecimento");
        validarCapacidade(produto.getPeso() * quantidade, getEspacoDisponivel());
    }

    private void validarCapacidade(double pesoNecessario, double espacoDisponivel) {
        Validador.exigir(pesoNecessario <= espacoDisponivel + TOLERANCIA_KG, String.format(
                "Capacidade excedida: são necessários %.2f kg, mas há apenas %.2f kg disponíveis.",
                pesoNecessario, espacoDisponivel));
    }

    public double calcularPesoOcupado() {
        double total = 0;
        for (Produto produto : produtos) {
            total += produto.calcularPesoTotal();
        }
        return total;
    }

    public double getEspacoDisponivel() {
        return Math.max(0, capacidadeMaxima - calcularPesoOcupado());
    }

    boolean contem(Produto produto) {
        return produtos.contains(produto);
    }

    @Override
    public List<Produto> getProdutos() {
        return Collections.unmodifiableList(produtos);
    }

    /** Produtos que podem ser vendidos: com estoque e dentro da validade. */
    @Override
    public List<Produto> getProdutosDisponiveis() {
        List<Produto> disponiveis = new ArrayList<>();
        for (Produto produto : produtos) {
            if (produto.isDisponivel()) {
                disponiveis.add(produto);
            }
        }
        return disponiveis;
    }

    @Override
    public List<Produto> getProdutosEmAlerta() {
        List<Produto> emAlerta = new ArrayList<>();
        for (Produto produto : produtos) {
            if (!produto.getAlertas().isEmpty()) {
                emAlerta.add(produto);
            }
        }
        return emAlerta;
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        this.nome = Validador.nome(nome, "Nome do armazém");
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public double getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public final void setCapacidadeMaxima(double capacidadeMaxima) {
        Validador.positivo(capacidadeMaxima, "Capacidade máxima");
        Validador.exigir(capacidadeMaxima + TOLERANCIA_KG >= calcularPesoOcupado(), String.format(
                "A capacidade não pode ser menor que os %.2f kg já ocupados.", calcularPesoOcupado()));
        this.capacidadeMaxima = capacidadeMaxima;
    }

    @Override
    public String toString() {
        return nome + " (" + endereco + ")";
    }
}
