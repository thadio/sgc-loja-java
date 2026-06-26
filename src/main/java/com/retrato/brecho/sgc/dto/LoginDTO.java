package com.retrato.brecho.sgc.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de entrada para autenticacao.
 */
public class LoginDTO {

    @NotBlank(message = "Username e obrigatorio")
    private String username;

    @NotBlank(message = "Senha e obrigatoria")
    private String senha;

    public LoginDTO() {}

    public LoginDTO(String username, String senha) {
        this.username = username;
        this.senha = senha;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
}
