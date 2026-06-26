package com.retrato.brecho.sgc.padrao.fabrica;

import com.retrato.brecho.sgc.dto.RelatorioDTO;
import com.retrato.brecho.sgc.padrao.estrategia.*;

import java.time.LocalDate;

/**
 * PATTERN: Factory
 *
 * Cria instancias de estrategias de relatorio a partir de um "tipo" (String/Enum).
 * Desacopla o codigo cliente da implementacao concreta de cada estrategia.
 *
 * Onde e aplicado:
 *  - FabricaRelatorio.garantir(TipoRelatorio) retorna a estrategia certa
 *    para o relatorio selecionado pelo usuario na interface Swing.
 *
 * Por que foi escolhido:
 *  - O codigo da tela de relatorio nao precisa conhecer todas as classes
 *    concretas. Apenas chama a factory informando o tipo desejado.
 *  - Facilita a adicao de novos tipos de relatorio sem alterar o codigo
 *    cliente (Open/Closed Principle).
 *
 * Beneficios arquiteturais:
 *  - Centraliza a logica de criacao em um unico ponto.
 *  - Torna explicito quais tipos de relatorio sao suportados.
 *  - Evita estruturas if/else ou switch espalhadas pelo codigo.
 */
public final class FabricaRelatorio {

    private FabricaRelatorio() {}

    public enum TipoRelatorio {
        POR_PRODUTO,
        POR_CLIENTE,
        POR_PERIODO,
        VENDAS_ANUAIS
    }

    /**
     * Retorna a estrategia correspondente ao tipo informado.
     */
    public static EstrategiaRelatorio criar(TipoRelatorio tipo) {
        return switch (tipo) {
            case POR_PRODUTO -> new EstrategiaRelatorioPorProduto();
            case POR_CLIENTE -> new EstrategiaRelatorioPorCliente();
            case POR_PERIODO -> new EstrategiaRelatorioPorPeriodo();
            case VENDAS_ANUAIS -> new EstrategiaRelatorioVendasAnuais();
        };
    }

    /**
     * Construtor de conveniencia que ja gera o RelatorioDTO pronto,
     * usado pela camada de UI / Controller.
     */
    public static RelatorioDTO gerar(TipoRelatorio tipo, LocalDate inicio, LocalDate fim, Long clienteId) {
        EstrategiaRelatorio estrategia = criar(tipo);
        return estrategia.gerarRelatorio(inicio, fim, clienteId);
    }
}
