package com.retrato.brecho.sgc.api;

import com.retrato.brecho.sgc.controlador.ControladorRelatorio;
import com.retrato.brecho.sgc.dto.RelatorioDTO;
import com.retrato.brecho.sgc.padrao.fabrica.FabricaRelatorio.TipoRelatorio;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * API REST de relatorios.
 *
 * O mesmo motor de relatorios usado pela tela Swing e chamado aqui. A resposta
 * traz dados agregados em dadosGrafico, prontos para tabela ou grafico web.
 */
@RestController
@RequestMapping("/api/relatorios")
public class RelatorioApiController {

    private final ControladorRelatorio controladorRelatorio;

    public RelatorioApiController(ControladorRelatorio controladorRelatorio) {
        this.controladorRelatorio = controladorRelatorio;
    }

    /**
     * Gera um relatorio.
     *
     * Tipos aceitos: POR_PRODUTO, POR_CLIENTE, POR_PERIODO, VENDAS_ANUAIS.
     * Datas devem usar ISO: AAAA-MM-DD.
     *
     * Exemplo:
     * GET /api/relatorios?tipo=POR_PERIODO&inicio=2026-01-01&fim=2026-12-31
     */
    @GetMapping
    public RelatorioDTO gerar(
            @RequestParam(defaultValue = "POR_PERIODO") TipoRelatorio tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) Long clienteId) {
        return controladorRelatorio.gerar(tipo, inicio, fim, clienteId);
    }
}
