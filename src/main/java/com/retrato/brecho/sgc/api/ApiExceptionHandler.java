package com.retrato.brecho.sgc.api;

import com.retrato.brecho.sgc.dominio.excecao.ExcecaoNegocio;
import com.retrato.brecho.sgc.dominio.excecao.RecursoNaoEncontrado;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduz excecoes da aplicacao para respostas HTTP consistentes.
 *
 * Este componente so afeta controllers REST. A interface Swing continua usando
 * seus dialogos de erro normalmente, porque ela nao passa pelo protocolo HTTP.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontrado.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErroDTO tratarNaoEncontrado(RecursoNaoEncontrado ex, HttpServletRequest request) {
        return erro(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(ExcecaoNegocio.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErroDTO tratarRegraDeNegocio(ExcecaoNegocio ex, HttpServletRequest request) {
        return erro(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErroDTO tratarValidacao(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ApiErroDTO erro = erro(HttpStatus.BAD_REQUEST, "Campos invalidos na requisicao.", request);
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(fieldError ->
                campos.put(fieldError.getField(), fieldError.getDefaultMessage()));
        erro.setCampos(campos);
        return erro;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErroDTO tratarJsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return erro(HttpStatus.BAD_REQUEST, "JSON invalido ou tipos de dados incompativeis.", request);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiErroDTO tratarErroInesperado(Exception ex, HttpServletRequest request) {
        return erro(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), request);
    }

    private ApiErroDTO erro(HttpStatus status, String mensagem, HttpServletRequest request) {
        return new ApiErroDTO(status.value(), status.getReasonPhrase(), mensagem, request.getRequestURI());
    }
}
