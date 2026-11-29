package br.cesupa.armazem.modelo;

import java.io.Serializable;

/** Endereço de um armazém; é criado e mantido pelo próprio Armazem (composição). */
public class Endereco implements Serializable {

    private static final long serialVersionUID = 1L;

    private String rua;
    private String numero;
    private String cidade;

    Endereco() {
        this("Rua não informada", "S/N", "Cidade não informada");
    }

    Endereco(String rua, String numero, String cidade) {
        setRua(rua);
        setNumero(numero);
        setCidade(cidade);
    }

    public String getRua() {
        return rua;
    }

    public final void setRua(String rua) {
        this.rua = Validador.nome(rua, "Rua");
    }

    public String getNumero() {
        return numero;
    }

    public final void setNumero(String numero) {
        this.numero = Validador.obrigatorio(numero, "Número");
    }

    public String getCidade() {
        return cidade;
    }

    public final void setCidade(String cidade) {
        this.cidade = Validador.nome(cidade, "Cidade");
    }

    @Override
    public String toString() {
        return rua + ", " + numero + " - " + cidade;
    }
}
