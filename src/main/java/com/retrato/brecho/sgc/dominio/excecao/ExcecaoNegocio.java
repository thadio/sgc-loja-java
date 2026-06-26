package com.retrato.brecho.sgc.dominio.excecao;

/**
 * Excecao generica para regras de negocio violadas.
 * Mapeada para HTTP 400 (ou exibida como dialog de erro no Swing).
 */
public class ExcecaoNegocio extends RuntimeException {
    public ExcecaoNegocio(String message) {
        super(message);
    }
}
