package com.retrato.brecho.sgc.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO para entrada/saida de dados de Cliente.
 * Usado para desacoplar a camada de apresentacao da entidade de dominio.
 */
public class ClienteDTO {

    private Long id;

    @NotBlank(message = "Nome e obrigatorio")
    @Size(min = 3, max = 150)
    private String nome;

    @NotBlank(message = "CPF e obrigatorio")
    @Pattern(regexp = "\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}", message = "CPF deve estar no formato 000.000.000-00")
    private String cpf;

    @Email(message = "Email invalido")
    private String email;

    @Pattern(regexp = "^$|\\(?\\d{2}\\)?\\s?\\d{4,5}-\\d{4}", message = "Telefone invalido")
    private String telefone;

    private String endereco;

    public ClienteDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
}
