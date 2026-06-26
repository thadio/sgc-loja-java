package com.retrato.brecho.sgc.controlador;

import com.retrato.brecho.sgc.aplicacao.ServicoRelatorio;
import com.retrato.brecho.sgc.dto.RelatorioDTO;
import com.retrato.brecho.sgc.padrao.fabrica.FabricaRelatorio.TipoRelatorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ControladorRelatorio {

    @Autowired
    private ServicoRelatorio relatorioService;

    public RelatorioDTO gerar(TipoRelatorio tipo, LocalDate inicio, LocalDate fim, Long clienteId) {
        return relatorioService.gerar(tipo, inicio, fim, clienteId);
    }
}
