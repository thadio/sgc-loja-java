package com.retrato.brecho.sgc.padrao.construtor;

import com.retrato.brecho.sgc.dominio.entidade.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Builder
 *
 * Construtor fluente para objetos Venda complexos, com varios itens e
 * informacoes opcionais (cliente, usuario, data, status).
 *
 * Onde e aplicado:
 *  - ServicoVenda.registrar(...) usa o ConstrutorVenda para montar
 *    a venda passo a passo.
 *
 * Por que foi escolhido:
 *  - Venda tem varios atributos (cliente, usuario, itens, valor, status)
 *    e a ordem de preenchimento era confusa com construtores longos.
 *  - Builder permite chamadas encadeadas legiveis e flexiveis.
 *
 * Beneficios arquiteturais:
 *  - Codigo mais legivel (vendaBuilder.comCliente(...).comItem(...)).
 *  - Construtores telescopicos sao eliminados.
 *  - Facilita evolucao da entidade sem quebrar pontos de criacao.
 */
public class ConstrutorVenda {

    private final Venda venda = new Venda();
    private final List<ItemVenda> itensTemp = new ArrayList<>();

    public ConstrutorVenda comCliente(Cliente cliente) {
        venda.setCliente(cliente);
        return this;
    }

    public ConstrutorVenda comUsuario(Usuario usuario) {
        venda.setUsuario(usuario);
        return this;
    }

    public ConstrutorVenda comData(java.time.LocalDateTime data) {
        venda.setDataVenda(data);
        return this;
    }

    public ConstrutorVenda comStatus(String status) {
        venda.setStatus(status);
        return this;
    }

    public ConstrutorVenda adicionarItem(Produto produto, int quantidade) {
        ItemVenda item = new ItemVenda(produto, quantidade);
        itensTemp.add(item);
        return this;
    }

    public ConstrutorVenda valorTotal(BigDecimal valor) {
        venda.setValorTotal(valor);
        return this;
    }

    /**
     * Finaliza a construcao, ligando os itens a venda e recalculando totais.
     */
    public Venda build() {
        itensTemp.forEach(venda::adicionarItem);
        venda.recalcularValorTotal();
        return venda;
    }
}
