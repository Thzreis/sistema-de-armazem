package br.cesupa.armazem.controller;

import br.cesupa.armazem.excecao.PersistenciaException;
import br.cesupa.armazem.excecao.RegraNegocioException;
import br.cesupa.armazem.modelo.SistemaArmazem;
import br.cesupa.armazem.modelo.Usuario;
import br.cesupa.armazem.util.Alertas;

/** Comportamento comum aos controladores das telas. */
public abstract class ControllerBase {

    private SistemaArmazem sistema;
    private Navegador navegador;

    void configurar(SistemaArmazem sistema, Navegador navegador, Usuario usuario) {
        this.sistema = sistema;
        this.navegador = navegador;
        aoAbrir(usuario);
    }

    /** Chamado quando a tela é aberta; no login, o usuário é nulo. */
    protected abstract void aoAbrir(Usuario usuario);

    /** Executa uma ação e informa ao usuário os erros de regra de negócio ou de gravação. */
    protected void executar(Runnable acao) {
        try {
            acao.run();
        } catch (RegraNegocioException | PersistenciaException e) {
            Alertas.erro(e.getMessage());
        }
    }

    protected SistemaArmazem getSistema() {
        return sistema;
    }

    protected Navegador getNavegador() {
        return navegador;
    }
}
