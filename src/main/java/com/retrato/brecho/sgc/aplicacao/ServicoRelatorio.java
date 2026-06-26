package com.retrato.brecho.sgc.aplicacao;

import com.retrato.brecho.sgc.dto.RelatorioDTO;
import com.retrato.brecho.sgc.padrao.fabrica.FabricaRelatorio;
import com.retrato.brecho.sgc.padrao.fabrica.FabricaRelatorio.TipoRelatorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class ServicoRelatorio {

    private final FabricaRelatorio fabricaRelatorio;

    public ServicoRelatorio(FabricaRelatorio fabricaRelatorio) {
        this.fabricaRelatorio = fabricaRelatorio;
    }

    @Transactional(readOnly = true)
    public RelatorioDTO gerar(TipoRelatorio tipo, LocalDate inicio, LocalDate fim, Long clienteId) {
        if (inicio == null) inicio = LocalDate.now().withDayOfYear(1);
        if (fim == null)    fim    = LocalDate.now();
        return fabricaRelatorio.gerar(tipo, inicio, fim, clienteId);
    }
}
