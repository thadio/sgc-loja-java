package com.retrato.brecho.sgc.padrao.singleton;

import com.retrato.brecho.sgc.dominio.entidade.Usuario;

import java.time.LocalDateTime;

/**
 * PATTERN: Singleton
 *
 * Centraliza a sessao do usuario logado na aplicacao Swing.
 * Garante que existe apenas UMA instancia disponivel em todo o sistema,
 * permitindo acesso global controlado a partir da UI.
 *
 * Onde e aplicado:
 *  - Armazena o usuario autenticado durante toda a execucao da aplicacao.
 *  - Disponibiliza o token de sessao com tempo de expiracao.
 *
 * Por que foi escolhido:
 *  - Apenas um usuario pode estar logado por vez na estacao desktop.
 *  - Varias telas (clientes, produtos, vendas, relatorios) precisam
 *    consultar rapidamente quem e o usuario logado para auditoria.
 *
 * Beneficios arquiteturais:
 *  - Acesso global controlado sem variaveis estaticas espalhadas.
 *  - Inicializacao pregaciosa (lazy) - a instancia so e criada quando
 *    alguem chama getInstance() pela primeira vez.
 *  - Thread-safe via synchronized block (double-checked locking).
 */
public class GerenciadorSessao {

    private static GerenciadorSessao instancia;

    private Usuario usuarioLogado;
    private String tokenSessao;
    private LocalDateTime expiracao;

    private GerenciadorSessao() {}

    public static GerenciadorSessao getInstance() {
        if (instancia == null) {
            synchronized (GerenciadorSessao.class) {
                if (instancia == null) {
                    instancia = new GerenciadorSessao();
                }
            }
        }
        return instancia;
    }

    public void iniciarSessao(Usuario usuario, String token, long minutosValidade) {
        this.usuarioLogado = usuario;
        this.tokenSessao = token;
        this.expiracao = LocalDateTime.now().plusMinutes(minutosValidade);
    }

    public void encerrarSessao() {
        this.usuarioLogado = null;
        this.tokenSessao = null;
        this.expiracao = null;
    }

    public boolean sessaoAtiva() {
        return usuarioLogado != null
                && expiracao != null
                && LocalDateTime.now().isBefore(expiracao);
    }

    public Usuario getUsuarioLogado() {
        if (!sessaoAtiva()) {
            throw new IllegalStateException("Nao ha sessao ativa.");
        }
        return usuarioLogado;
    }

    public String getTokenSessao() { return tokenSessao; }
    public LocalDateTime getExpiracao() { return expiracao; }
}
