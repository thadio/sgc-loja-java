package com.retrato.brecho.sgc.padrao.estrategia;

import com.retrato.brecho.sgc.dominio.entidade.ItemVenda;
import com.retrato.brecho.sgc.dominio.entidade.Venda;
import com.retrato.brecho.sgc.dto.RelatorioDTO;
import com.retrato.brecho.sgc.repositorio.RepositorioVenda;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Strategy: total vendido por produto dentro do periodo.
 */
@Component
public class EstrategiaRelatorioPorProduto implements EstrategiaRelatorio {

    @Autowired
    private RepositorioVenda vendaRepository;

    @Override
    public RelatorioDTO gerarRelatorio(LocalDate inicio, LocalDate fim, Long clienteId) {
        RelatorioDTO dto = new RelatorioDTO();
        dto.setTitulo("Relatorio de Vendas por Produto");
        dto.setDataInicio(inicio);
        dto.setDataFim(fim);

        List<Venda> vendas = vendaRepository.findByPeriodo(
                inicio.atStartOfDay(),
                fim.atTime(23, 59, 59)
        );

        Map<String, BigDecimal> totais = new LinkedHashMap<>();
        Map<String, Integer> quantidades = new HashMap<>();
        BigDecimal totalGeral = BigDecimal.ZERO;
        int totalItens = 0;

        for (Venda v : vendas) {
            for (ItemVenda it : v.getItens()) {
                String nome = it.getProduto().getNome();
                totais.merge(nome, it.getSubtotal(), BigDecimal::add);
                quantidades.merge(nome, it.getQuantidade(), Integer::sum);
                totalGeral = totalGeral.add(it.getSubtotal());
                totalItens += it.getQuantidade();
            }
        }

        dto.setDadosGrafico(totais);
        dto.setTotalRegistros(totalItens);
        dto.setValorTotalGeral(totalGeral);
        return dto;
    }
}
