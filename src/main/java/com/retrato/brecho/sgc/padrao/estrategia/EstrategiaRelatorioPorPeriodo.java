package com.retrato.brecho.sgc.padrao.estrategia;

import com.retrato.brecho.sgc.dominio.entidade.Venda;
import com.retrato.brecho.sgc.dto.RelatorioDTO;
import com.retrato.brecho.sgc.repositorio.RepositorioVenda;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Strategy: total de vendas agrupado por dia dentro do periodo.
 */
@Component
public class EstrategiaRelatorioPorPeriodo implements EstrategiaRelatorio {

    @Autowired
    private RepositorioVenda vendaRepository;

    @Override
    public RelatorioDTO gerarRelatorio(LocalDate inicio, LocalDate fim, Long clienteId) {
        RelatorioDTO dto = new RelatorioDTO();
        dto.setTitulo("Relatorio de Vendas por Periodo");
        dto.setDataInicio(inicio);
        dto.setDataFim(fim);

        List<Venda> vendas = vendaRepository.findByPeriodo(
                inicio.atStartOfDay(),
                fim.atTime(23, 59, 59)
        );

        Map<String, BigDecimal> totais = new TreeMap<>();
        BigDecimal totalGeral = BigDecimal.ZERO;

        for (Venda v : vendas) {
            String chave = v.getDataVenda().toLocalDate().toString();
            totais.merge(chave, v.getValorTotal(), BigDecimal::add);
            totalGeral = totalGeral.add(v.getValorTotal());
        }

        dto.setDadosGrafico(totais);
        dto.setTotalRegistros(vendas.size());
        dto.setValorTotalGeral(totalGeral);
        return dto;
    }
}
