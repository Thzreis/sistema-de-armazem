package br.cesupa.armazem.modelo;

public class GerenteArmazem extends Usuario {

    private static final long serialVersionUID = 1L;

    private Armazem armazem;

    public GerenteArmazem() {
        super();
    }

    public GerenteArmazem(String nome, String email, String senha) {
        super(nome, email, senha);
    }

    public GerenteArmazem(String nome, String email, String senha, Armazem armazem) {
        this(nome, email, senha);
        setArmazem(armazem);
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.GERENTE;
    }

    public boolean possuiArmazem() {
        return armazem != null;
    }

    public Armazem getArmazem() {
        return armazem;
    }

    public final void setArmazem(Armazem armazem) {
        Validador.exigir(armazem != null, "Armazém deve ser informado.");
        this.armazem = armazem;
    }
}
