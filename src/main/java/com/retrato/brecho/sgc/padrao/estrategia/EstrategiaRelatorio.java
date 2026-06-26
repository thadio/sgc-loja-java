package com.retrato.brecho.sgc.padrao.estrategia;

import com.retrato.brecho.sgc.dto.RelatorioDTO;

import java.time.LocalDate;

/**
 * PATTERN: Strategy
 *
 * Interface comum para os algoritmos de geracao de relatorios.
 * Cada implementacao concreta sabe como produzir seu tipo especifico
 * de relatorio (por produto, por cliente, por periodo, anual).
 *
 * Onde e aplicado:
 *  - EstrategiaRelatorioPorProduto
 *  - EstrategiaRelatorioPorCliente
 *  - EstrategiaRelatorioPorPeriodo
 *  - EstrategiaRelatorioVendasAnuais
 *
 * Por que foi escolhido:
 *  - Os diferentes tipos de relatorio sao variantes de um mesmo algoritmo.
 *  - O codigo cliente (UI) quer trocar dinamicamente a estrategia sem
 *    precisar de grandes estruturas condicionais.
 *
 * Beneficios arquiteturais:
 *  - Cada estrategia pode ser testada isoladamente.
 *  - Adicionar um novo tipo de relatorio e' trivial: basta criar uma
 *    nova implementacao desta interface.
 */
public interface EstrategiaRelatorio {

    /**
     * Gera o relatorio para o intervalo informado.
     * @param inicio data inicial (inclusiva)
     * @param fim data final (inclusiva)
     * @param clienteId opcional, usado no relatorio por cliente
     */
    RelatorioDTO gerarRelatorio(LocalDate inicio, LocalDate fim, Long clienteId);
}
