package br.cesupa.armazem.modelo;

import br.cesupa.armazem.excecao.RegraNegocioException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Ponto de entrada do modelo: reúne usuários, armazéns e pedidos para os controladores. */
public class SistemaArmazem {

    private final Persistivel persistencia;
    private final DadosSistema dados;
    private boolean alteracoesPendentes;

    public SistemaArmazem(Persistivel persistencia) {
        this.persistencia = persistencia;
        this.dados = persistencia.carregar();
    }

    public Usuario cadastrarUsuario(Perfil perfil, String nome, String email, String senha) {
        Validador.exigir(perfil != null, "Selecione o perfil do usuário.");
        Usuario usuario = perfil.criarUsuario(nome, email, senha);
        for (Usuario existente : dados.getUsuarios()) {
            Validador.exigir(!existente.getEmail().equalsIgnoreCase(usuario.getEmail()),
                    "Já existe um usuário com este e-mail.");
        }
        dados.getUsuarios().add(usuario);
        registrarAlteracao();
        return usuario;
    }

    public Usuario autenticar(String email, String senha) {
        for (Usuario usuario : dados.getUsuarios()) {
            if (usuario.autenticar(email, senha)) {
                return usuario;
            }
        }
        throw new RegraNegocioException("E-mail ou senha incorretos.");
    }

    /** Cadastra o armazém do gerente ou, se ele já tiver um, atualiza os seus dados. */
    public void salvarArmazem(GerenteArmazem gerente, String nome, String rua, String numero,
                              String cidade, double capacidade) {
        if (gerente.possuiArmazem()) {
            gerente.getArmazem().atualizarDados(nome, rua, numero, cidade, capacidade);
        } else {
            Armazem armazem = new Armazem(nome, rua, numero, cidade, capacidade);
            gerente.setArmazem(armazem);
            dados.getArmazens().add(armazem);
        }
        registrarAlteracao();
    }

    public void finalizarPedido(Pedido pedido) {
        pedido.finalizar();
        dados.getPedidos().add(pedido);
        registrarAlteracao();
    }

    public List<Pedido> listarPedidos(Cliente cliente) {
        List<Pedido> doCliente = new ArrayList<>();
        for (Pedido pedido : dados.getPedidos()) {
            if (pedido.getCliente() == cliente) {
                doCliente.add(pedido);
            }
        }
        return doCliente;
    }

    public List<Armazem> getArmazens() {
        return Collections.unmodifiableList(dados.getArmazens());
    }

    public void salvar() {
        persistencia.salvar(dados);
        alteracoesPendentes = false;
    }

    public void registrarAlteracao() {
        alteracoesPendentes = true;
    }

    public boolean possuiAlteracoesPendentes() {
        return alteracoesPendentes;
    }
}
