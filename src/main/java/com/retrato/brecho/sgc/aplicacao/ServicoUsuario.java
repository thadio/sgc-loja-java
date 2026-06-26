package com.retrato.brecho.sgc.aplicacao;

import com.retrato.brecho.sgc.dominio.entidade.Perfil;
import com.retrato.brecho.sgc.dominio.entidade.Usuario;
import com.retrato.brecho.sgc.dominio.excecao.ExcecaoNegocio;
import com.retrato.brecho.sgc.dominio.excecao.RecursoNaoEncontrado;
import com.retrato.brecho.sgc.dto.LoginDTO;
import com.retrato.brecho.sgc.padrao.singleton.GerenciadorSessao;
import com.retrato.brecho.sgc.repositorio.RepositorioUsuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ServicoUsuario {

    @Autowired
    private RepositorioUsuario usuarioRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private static final long MINUTOS_SESSAO = 60;

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    @Transactional
    public Usuario cadastrar(String username, String senha, Perfil perfil) {
        if (username == null || username.isBlank()) {
            throw new ExcecaoNegocio("Username e obrigatorio");
        }
        if (senha == null || senha.length() < 6) {
            throw new ExcecaoNegocio("Senha deve ter ao menos 6 caracteres");
        }
        if (usuarioRepository.existsByUsername(username)) {
            throw new ExcecaoNegocio("Ja existe usuario com o username " + username);
        }

        Usuario usuario = new Usuario(username, encoder.encode(senha),
                perfil != null ? perfil : Perfil.VENDEDOR);
        return usuarioRepository.save(usuario);
    }

    /**
     * Autentica o usuario, gerando um token de sessao com tempo de expiracao.
     */
    @Transactional
    public Usuario autenticar(LoginDTO login) {
        Usuario usuario = usuarioRepository.findByUsername(login.getUsername())
                .orElseThrow(() -> new ExcecaoNegocio("Usuario ou senha invalidos"));

        if (!encoder.matches(login.getSenha(), usuario.getSenha())) {
            throw new ExcecaoNegocio("Usuario ou senha invalidos");
        }

        String token = UUID.randomUUID().toString();
        usuario.setTokenSessao(token);
        usuario.setTokenExpiracao(LocalDateTime.now().plusMinutes(MINUTOS_SESSAO));
        usuario.setUltimoAcesso(LocalDateTime.now());
        usuarioRepository.save(usuario);

        GerenciadorSessao.getInstance().iniciarSessao(usuario, token, MINUTOS_SESSAO);
        return usuario;
    }

    public void logout() {
        GerenciadorSessao.getInstance().encerrarSessao();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontrado("Usuario nao encontrado: id=" + id));
    }
}
