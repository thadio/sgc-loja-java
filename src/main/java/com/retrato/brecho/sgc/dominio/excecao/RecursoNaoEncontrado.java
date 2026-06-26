package com.retrato.brecho.sgc.dominio.excecao;

/**
 * Excecao lancada quando um recurso nao e encontrado.
 */
public class RecursoNaoEncontrado extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RecursoNaoEncontrado(String message) {
        super(message);
    }
}
