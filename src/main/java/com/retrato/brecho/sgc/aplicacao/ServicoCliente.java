package com.retrato.brecho.sgc.aplicacao;

import com.retrato.brecho.sgc.dominio.entidade.Cliente;
import com.retrato.brecho.sgc.dominio.excecao.ExcecaoNegocio;
import com.retrato.brecho.sgc.dominio.excecao.RecursoNaoEncontrado;
import com.retrato.brecho.sgc.dto.ClienteDTO;
import com.retrato.brecho.sgc.repositorio.RepositorioCliente;
import com.retrato.brecho.sgc.repositorio.RepositorioVenda;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServicoCliente {

    @Autowired
    private RepositorioCliente clienteRepository;

    @Autowired
    private RepositorioVenda vendaRepository;

    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Cliente> buscarPorNome(String nome) {
        return clienteRepository.findByNomeContainingIgnoreCase(nome);
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontrado("Cliente nao encontrado: id=" + id));
    }

    @Transactional
    public Cliente salvar(ClienteDTO dto) {
        validar(dto);

        Cliente cliente = new Cliente();
        copiarParaEntidade(dto, cliente);

        // regra: CPF nao pode ser duplicado
        if (cliente.getCpf() != null) {
            clienteRepository.findByCpf(cliente.getCpf()).ifPresent(existente -> {
                if (dto.getId() == null || !existente.getId().equals(dto.getId())) {
                    throw new ExcecaoNegocio("Ja existe cliente cadastrado com o CPF " + cliente.getCpf());
                }
            });
        }

        return clienteRepository.save(cliente);
    }

    @Transactional
    public void excluir(Long id) {
        Cliente cliente = buscarPorId(id);

        // regra: cliente nao pode ser removido se possuir vendas registradas
        long total = vendaRepository.countByCliente(cliente);
        if (total > 0) {
            throw new ExcecaoNegocio(
                    "Cliente possui " + total + " venda(s) registrada(s) e nao pode ser removido.");
        }

        clienteRepository.delete(cliente);
    }

    private void validar(ClienteDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            throw new ExcecaoNegocio("Nome e obrigatorio");
        }
        if (dto.getCpf() == null || !dto.getCpf().matches("\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}")) {
            throw new ExcecaoNegocio("CPF deve estar no formato 000.000.000-00");
        }
        if (dto.getEmail() != null && !dto.getEmail().isBlank()
                && !dto.getEmail().matches("^[\\w.+\\-]+@[\\w\\-]+(\\.[\\w\\-]+)+$")) {
            throw new ExcecaoNegocio("Email invalido");
        }
    }

    private void copiarParaEntidade(ClienteDTO dto, Cliente cliente) {
        cliente.setId(dto.getId());
        cliente.setNome(dto.getNome());
        cliente.setCpf(dto.getCpf());
        cliente.setEmail(normalizarOpcional(dto.getEmail()));
        cliente.setTelefone(normalizarOpcional(dto.getTelefone()));
        cliente.setEndereco(normalizarOpcional(dto.getEndereco()));
    }

    private String normalizarOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
