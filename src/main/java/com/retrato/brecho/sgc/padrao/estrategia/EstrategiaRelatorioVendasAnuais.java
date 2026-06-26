package com.retrato.brecho.sgc.padrao.estrategia;

import com.retrato.brecho.sgc.dto.RelatorioDTO;
import com.retrato.brecho.sgc.repositorio.RepositorioVenda;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Strategy: total de vendas agrupado por ano. Usado para gerar
 * a representacao grafica anual solicitada no requisito.
 */
@Component
public class EstrategiaRelatorioVendasAnuais implements EstrategiaRelatorio {

    @Autowired
    private RepositorioVenda vendaRepository;

    @Override
    public RelatorioDTO gerarRelatorio(LocalDate inicio, LocalDate fim, Long clienteId) {
        RelatorioDTO dto = new RelatorioDTO();
        dto.setTitulo("Representacao Grafica - Vendas Anuais");
        dto.setDataInicio(inicio);
        dto.setDataFim(fim);

        List<Object[]> linhas = vendaRepository.totalVendasPorAno();

        Map<String, BigDecimal> totais = new LinkedHashMap<>();
        BigDecimal totalGeral = BigDecimal.ZERO;

        for (Object[] linha : linhas) {
            Integer ano = ((Number) linha[0]).intValue();
            BigDecimal total = (BigDecimal) linha[1];
            totais.put(ano.toString(), total);
            totalGeral = totalGeral.add(total);
        }

        dto.setDadosGrafico(totais);
        dto.setTotalRegistros(totais.size());
        dto.setValorTotalGeral(totalGeral);
        return dto;
    }
}
