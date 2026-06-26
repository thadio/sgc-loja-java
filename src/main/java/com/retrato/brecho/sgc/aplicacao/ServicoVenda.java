package com.retrato.brecho.sgc.aplicacao;

import com.retrato.brecho.sgc.dominio.entidade.*;
import com.retrato.brecho.sgc.dominio.excecao.ExcecaoNegocio;
import com.retrato.brecho.sgc.dominio.excecao.RecursoNaoEncontrado;
import com.retrato.brecho.sgc.dto.ItemVendaDTO;
import com.retrato.brecho.sgc.dto.VendaDTO;
import com.retrato.brecho.sgc.padrao.construtor.ConstrutorVenda;
import com.retrato.brecho.sgc.repositorio.RepositorioCliente;
import com.retrato.brecho.sgc.repositorio.RepositorioProduto;
import com.retrato.brecho.sgc.repositorio.RepositorioUsuario;
import com.retrato.brecho.sgc.repositorio.RepositorioVenda;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ServicoVenda {

    @Autowired
    private RepositorioVenda vendaRepository;

    @Autowired
    private RepositorioCliente clienteRepository;

    @Autowired
    private RepositorioProduto produtoRepository;

    @Autowired
    private RepositorioUsuario usuarioRepository;

    @Autowired
    private ServicoProduto produtoService;

    @Transactional(readOnly = true)
    public List<Venda> listarTodas() {
        return vendaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Venda buscarPorId(Long id) {
        return vendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontrado("Venda nao encontrada: id=" + id));
    }

    /**
     * Registra uma venda aplicando TODAS as regras de negocio:
     * - Nao permite venda sem itens.
     * - Verifica estoque de cada produto.
     * - Calcula valor total a partir dos itens.
     * - Atualiza o estoque.
     * - Associa cliente e usuario responsavel.
     */
    @Transactional
    public Venda registrar(VendaDTO dto) {
        if (dto.getItens() == null || dto.getItens().isEmpty()) {
            throw new ExcecaoNegocio("Nao e permitido registrar venda sem itens.");
        }

        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new RecursoNaoEncontrado(
                        "Cliente nao encontrado: id=" + dto.getClienteId()));

        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new RecursoNaoEncontrado(
                        "Usuario nao encontrado: id=" + dto.getUsuarioId()));

        // Builder para montar a venda de forma fluente
        ConstrutorVenda builder = new ConstrutorVenda()
                .comCliente(cliente)
                .comUsuario(usuario)
                .comData(dto.getDataVenda() != null ? dto.getDataVenda() : LocalDateTime.now())
                .comStatus("CONCLUIDA");

        // Validar estoque antes de tudo
        for (ItemVendaDTO itemDto : dto.getItens()) {
            Produto produto = produtoRepository.findById(itemDto.getProdutoId())
                    .orElseThrow(() -> new RecursoNaoEncontrado(
                            "Produto nao encontrado: id=" + itemDto.getProdutoId()));

            if (!produto.temEstoqueSuficiente(itemDto.getQuantidade())) {
                throw new ExcecaoNegocio(
                        "Estoque insuficiente para " + produto.getNome()
                        + " (disponivel: " + produto.getQuantidadeEstoque()
                        + ", solicitado: " + itemDto.getQuantidade() + ").");
            }
        }

        // Agora monta os itens e calcula valor total
        for (ItemVendaDTO itemDto : dto.getItens()) {
            Produto produto = produtoRepository.findById(itemDto.getProdutoId())
                    .orElseThrow(() -> new RecursoNaoEncontrado(
                            "Produto nao encontrado: id=" + itemDto.getProdutoId()));
            builder.adicionarItem(produto, itemDto.getQuantidade());
        }

        Venda venda = builder.build();

        // Debitar estoque de cada produto
        for (ItemVenda item : venda.getItens()) {
            produtoService.debitarEstoque(item.getProduto().getId(), item.getQuantidade());
        }

        return vendaRepository.save(venda);
    }

    public VendaDTO toDTO(Venda venda) {
        VendaDTO dto = new VendaDTO();
        dto.setId(venda.getId());
        dto.setDataVenda(venda.getDataVenda());
        dto.setClienteId(venda.getCliente().getId());
        dto.setClienteNome(venda.getCliente().getNome());
        dto.setUsuarioId(venda.getUsuario().getId());
        dto.setUsuarioNome(venda.getUsuario().getUsername());
        dto.setValorTotal(venda.getValorTotal());
        dto.setStatus(venda.getStatus());

        List<ItemVendaDTO> itens = new ArrayList<>();
        for (ItemVenda it : venda.getItens()) {
            itens.add(new ItemVendaDTO(
                    it.getProduto().getId(),
                    it.getProduto().getNome(),
                    it.getQuantidade(),
                    it.getPrecoUnitario(),
                    it.getSubtotal()
            ));
        }
        dto.setItens(itens);
        return dto;
    }
}
