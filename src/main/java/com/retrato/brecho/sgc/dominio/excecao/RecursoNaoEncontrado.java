package com.retrato.brecho.sgc.dominio.excecao;

/**
 * Excecao lancada quando um recurso nao e encontrado.
 */
public class RecursoNaoEncontrado extends RuntimeException {
    public RecursoNaoEncontrado(String message) {
        super(message);
    }
}
