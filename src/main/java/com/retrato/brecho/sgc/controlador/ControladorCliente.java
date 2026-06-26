package com.retrato.brecho.sgc.controlador;

import com.retrato.brecho.sgc.aplicacao.ServicoCliente;
import com.retrato.brecho.sgc.dominio.entidade.Cliente;
import com.retrato.brecho.sgc.dto.ClienteDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ControladorCliente {

    @Autowired
    private ServicoCliente clienteService;

    public List<Cliente> listarTodos() {
        return clienteService.listarTodos();
    }

    public List<Cliente> buscarPorNome(String nome) {
        return clienteService.buscarPorNome(nome);
    }

    public Cliente buscarPorId(Long id) {
        return clienteService.buscarPorId(id);
    }

    public Cliente salvar(ClienteDTO dto) {
        return clienteService.salvar(dto);
    }

    public void excluir(Long id) {
        clienteService.excluir(id);
    }
}
