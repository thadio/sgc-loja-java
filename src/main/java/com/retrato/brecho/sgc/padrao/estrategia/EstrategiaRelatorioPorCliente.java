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
 * Strategy: total comprado por cliente (no periodo, opcionalmente
 * filtrado por um cliente especifico).
 */
@Component
public class EstrategiaRelatorioPorCliente implements EstrategiaRelatorio {

    @Autowired
    private RepositorioVenda vendaRepository;

    @Override
    public RelatorioDTO gerarRelatorio(LocalDate inicio, LocalDate fim, Long clienteId) {
        RelatorioDTO dto = new RelatorioDTO();
        dto.setTitulo("Relatorio de Vendas por Cliente");
        dto.setDataInicio(inicio);
        dto.setDataFim(fim);

        List<Venda> vendas = vendaRepository.findByPeriodo(
                inicio.atStartOfDay(),
                fim.atTime(23, 59, 59)
        );

        if (clienteId != null) {
            vendas.removeIf(v -> !v.getCliente().getId().equals(clienteId));
        }

        Map<String, BigDecimal> totais = new LinkedHashMap<>();
        BigDecimal totalGeral = BigDecimal.ZERO;

        for (Venda v : vendas) {
            String nome = v.getCliente().getNome();
            totais.merge(nome, v.getValorTotal(), BigDecimal::add);
            totalGeral = totalGeral.add(v.getValorTotal());
        }

        dto.setDadosGrafico(totais);
        dto.setTotalRegistros(vendas.size());
        dto.setValorTotalGeral(totalGeral);
        return dto;
    }
}
