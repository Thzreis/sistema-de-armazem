package br.cesupa.armazem.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Conjunto de dados gravado em arquivo (RN10). Gravar tudo junto preserva as referências entre objetos. */
public class DadosSistema implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Armazem> armazens = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();

    List<Usuario> getUsuarios() {
        return usuarios;
    }

    List<Armazem> getArmazens() {
        return armazens;
    }

    List<Pedido> getPedidos() {
        return pedidos;
    }
}
