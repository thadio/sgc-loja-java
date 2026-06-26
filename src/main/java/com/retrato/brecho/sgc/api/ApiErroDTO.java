package com.retrato.brecho.sgc.api;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Resposta padronizada de erro para a API REST.
 *
 * Em vez de devolver stack trace ou mensagens diferentes em cada endpoint,
 * todos os erros HTTP usam este formato. Isso facilita testes no Swagger,
 * Postman ou curl e deixa claro o que o cliente da API precisa corrigir.
 */
public class ApiErroDTO {

    private LocalDateTime dataHora = LocalDateTime.now();
    private int status;
    private String erro;
    private String mensagem;
    private String caminho;
    private Map<String, String> campos;

    public ApiErroDTO() {}

    public ApiErroDTO(int status, String erro, String mensagem, String caminho) {
        this.status = status;
        this.erro = erro;
        this.mensagem = mensagem;
        this.caminho = caminho;
    }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getErro() { return erro; }
    public void setErro(String erro) { this.erro = erro; }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }

    public String getCaminho() { return caminho; }
    public void setCaminho(String caminho) { this.caminho = caminho; }

    public Map<String, String> getCampos() { return campos; }
    public void setCampos(Map<String, String> campos) { this.campos = campos; }
}
