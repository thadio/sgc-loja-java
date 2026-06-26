package com.retrato.brecho.sgc.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Endpoint simples para verificar se a API subiu.
 *
 * Use no navegador ou no terminal:
 * curl http://localhost:8080/api/status
 */
@RestController
@RequestMapping("/api/status")
public class ApiStatusController {

    @GetMapping
    public Map<String, Object> status() {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("aplicacao", "SGC Retrato Brecho");
        resposta.put("api", "online");
        resposta.put("swagger", "http://localhost:8080/swagger-ui.html");
        resposta.put("dataHora", LocalDateTime.now());
        return resposta;
    }
}
