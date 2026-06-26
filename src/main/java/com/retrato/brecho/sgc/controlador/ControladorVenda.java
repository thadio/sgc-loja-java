package com.retrato.brecho.sgc.controlador;

import com.retrato.brecho.sgc.aplicacao.ServicoVenda;
import com.retrato.brecho.sgc.dominio.entidade.Venda;
import com.retrato.brecho.sgc.dto.VendaDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ControladorVenda {

    @Autowired
    private ServicoVenda vendaService;

    public List<Venda> listarTodas() {
        return vendaService.listarTodas();
    }

    public Venda buscarPorId(Long id) {
        return vendaService.buscarPorId(id);
    }

    public Venda registrar(VendaDTO dto) {
        return vendaService.registrar(dto);
    }

    public VendaDTO toDTO(Venda venda) {
        return vendaService.toDTO(venda);
    }
}
