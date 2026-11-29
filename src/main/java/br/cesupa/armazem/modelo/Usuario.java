package br.cesupa.armazem.modelo;

import java.io.Serializable;

/** Superclasse dos usuários do sistema. */
public abstract class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final int TAMANHO_MINIMO_SENHA = 6;

    private String nome;
    private String email;
    private String senha;

    /** Cria um usuário ainda sem credenciais, que não consegue se autenticar. */
    protected Usuario() {
        setNome("Novo usuário");
    }

    protected Usuario(String nome, String email, String senha) {
        setNome(nome);
        setEmail(email);
        setSenha(senha);
    }

    public abstract Perfil getPerfil();

    public boolean autenticar(String email, String senha) {
        return this.email != null && this.senha != null && email != null
                && this.email.equalsIgnoreCase(email.trim()) && this.senha.equals(senha);
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        this.nome = Validador.nome(nome, "Nome do usuário");
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        Validador.exigir(email != null && email.contains("@"), "E-mail deve conter \"@\".");
        this.email = email.trim();
    }

    /** A senha não possui get: só pode ser conferida por autenticar(). */
    public final void setSenha(String senha) {
        Validador.exigir(senha != null && senha.length() >= TAMANHO_MINIMO_SENHA,
                "Senha deve ter no mínimo " + TAMANHO_MINIMO_SENHA + " caracteres.");
        this.senha = senha;
    }
}
