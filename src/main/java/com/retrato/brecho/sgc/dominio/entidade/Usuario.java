package com.retrato.brecho.sgc.dominio.entidade;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Entidade que representa um usuario do sistema.
 * A senha e armazenada criptografada com BCrypt.
 */
@Entity
@Table(name = "usuarios", uniqueConstraints = {
        @UniqueConstraint(columnNames = "username", name = "uk_usuario_username")
})
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Username e obrigatorio")
    @Size(min = 3, max = 50)
    @Column(nullable = false, length = 50)
    private String username;

    /** Senha em formato BCrypt. Nunca armazenar em texto puro. */
    @NotBlank(message = "Senha e obrigatoria")
    @Column(nullable = false, length = 100)
    private String senha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Perfil perfil = Perfil.VENDEDOR;

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao = LocalDateTime.now();

    @Column(name = "ultimo_acesso")
    private LocalDateTime ultimoAcesso;

    /** Token de sessao com tempo de expiracao. */
    @Column(name = "token_sessao", length = 100)
    private String tokenSessao;

    @Column(name = "token_expiracao")
    private LocalDateTime tokenExpiracao;

    public Usuario() {}

    public Usuario(String username, String senha, Perfil perfil) {
        this.username = username;
        this.senha = senha;
        this.perfil = perfil;
    }

    // ====== Getters / Setters ======
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }

    public LocalDateTime getUltimoAcesso() { return ultimoAcesso; }
    public void setUltimoAcesso(LocalDateTime ultimoAcesso) { this.ultimoAcesso = ultimoAcesso; }

    public String getTokenSessao() { return tokenSessao; }
    public void setTokenSessao(String tokenSessao) { this.tokenSessao = tokenSessao; }

    public LocalDateTime getTokenExpiracao() { return tokenExpiracao; }
    public void setTokenExpiracao(LocalDateTime tokenExpiracao) { this.tokenExpiracao = tokenExpiracao; }
}
