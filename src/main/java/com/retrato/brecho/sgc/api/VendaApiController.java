package com.retrato.brecho.sgc.api;

import com.retrato.brecho.sgc.controlador.ControladorVenda;
import com.retrato.brecho.sgc.dominio.entidade.Venda;
import com.retrato.brecho.sgc.dto.VendaDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * API REST de vendas.
 *
 * Para registrar uma venda, envie clienteId, usuarioId e a lista de itens.
 * O valor total e o estoque sao calculados pela regra de negocio existente.
 */
@RestController
@RequestMapping("/api/vendas")
public class VendaApiController {

    private final ControladorVenda controladorVenda;

    public VendaApiController(ControladorVenda controladorVenda) {
        this.controladorVenda = controladorVenda;
    }

    /** Lista as vendas registradas, ja convertidas para DTO. */
    @GetMapping
    public List<VendaDTO> listar() {
        return controladorVenda.listarTodas().stream()
                .map(controladorVenda::toDTO)
                .toList();
    }

    /** Busca uma venda pelo identificador. */
    @GetMapping("/{id}")
    public VendaDTO buscarPorId(@PathVariable Long id) {
        return controladorVenda.toDTO(controladorVenda.buscarPorId(id));
    }

    /**
     * Registra uma nova venda.
     *
     * Exemplo minimo de JSON:
     * {"clienteId":1,"usuarioId":1,"itens":[{"produtoId":1,"quantidade":2}]}
     */
    @PostMapping
    public ResponseEntity<VendaDTO> registrar(@Valid @RequestBody VendaDTO dto) {
        dto.setId(null);
        Venda venda = controladorVenda.registrar(dto);
        return ResponseEntity
                .created(URI.create("/api/vendas/" + venda.getId()))
                .body(controladorVenda.toDTO(venda));
    }
}
