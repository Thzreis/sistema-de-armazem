package br.cesupa.armazem.modelo;

/** Perfis de acesso; cada um sabe criar o tipo de usuário correspondente. */
public enum Perfil {

    CLIENTE("Cliente") {
        @Override
        public Usuario criarUsuario(String nome, String email, String senha) {
            return new Cliente(nome, email, senha);
        }
    },
    GERENTE("Gerente do Armazém") {
        @Override
        public Usuario criarUsuario(String nome, String email, String senha) {
            return new GerenteArmazem(nome, email, senha);
        }
    };

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    public abstract Usuario criarUsuario(String nome, String email, String senha);

    @Override
    public String toString() {
        return descricao;
    }
}
