package com.retrato.brecho.sgc.controlador;

import com.retrato.brecho.sgc.aplicacao.ServicoUsuario;
import com.retrato.brecho.sgc.dominio.entidade.Perfil;
import com.retrato.brecho.sgc.dominio.entidade.Usuario;
import com.retrato.brecho.sgc.dto.LoginDTO;
import com.retrato.brecho.sgc.padrao.singleton.GerenciadorSessao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ControladorUsuario {

    @Autowired
    private ServicoUsuario usuarioService;

    public List<Usuario> listarTodos() {
        return usuarioService.listarTodos();
    }

    public Usuario autenticar(LoginDTO login) {
        return usuarioService.autenticar(login);
    }

    public void logout() {
        usuarioService.logout();
    }

    public Usuario cadastrar(String username, String senha, Perfil perfil) {
        return usuarioService.cadastrar(username, senha, perfil);
    }

    public boolean usuarioLogado() {
        return GerenciadorSessao.getInstance().sessaoAtiva();
    }
}
