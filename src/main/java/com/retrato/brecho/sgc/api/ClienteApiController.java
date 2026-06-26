package com.retrato.brecho.sgc.api;

import com.retrato.brecho.sgc.controlador.ControladorCliente;
import com.retrato.brecho.sgc.dominio.entidade.Cliente;
import com.retrato.brecho.sgc.dto.ClienteDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * API REST de clientes.
 *
 * A tela Swing continua usando ControladorCliente diretamente. Este controller
 * reaproveita o mesmo controlador para expor as mesmas regras por HTTP.
 */
@RestController
@RequestMapping("/api/clientes")
public class ClienteApiController {

    private final ControladorCliente controladorCliente;

    public ClienteApiController(ControladorCliente controladorCliente) {
        this.controladorCliente = controladorCliente;
    }

    /**
     * Lista todos os clientes ou filtra por nome quando o parametro for enviado.
     * Exemplo: GET /api/clientes?nome=maria
     */
    @GetMapping
    public List<ClienteDTO> listar(@RequestParam(required = false) String nome) {
        List<Cliente> clientes = nome == null || nome.isBlank()
                ? controladorCliente.listarTodos()
                : controladorCliente.buscarPorNome(nome);
        return clientes.stream().map(this::toDTO).toList();
    }

    /** Busca um cliente pelo identificador gerado pelo banco. */
    @GetMapping("/{id}")
    public ClienteDTO buscarPorId(@PathVariable Long id) {
        return toDTO(controladorCliente.buscarPorId(id));
    }

    /** Cria um cliente. O campo id deve ser omitido no JSON de entrada. */
    @PostMapping
    public ResponseEntity<ClienteDTO> criar(@Valid @RequestBody ClienteDTO dto) {
        dto.setId(null);
        Cliente salvo = controladorCliente.salvar(dto);
        return ResponseEntity
                .created(URI.create("/api/clientes/" + salvo.getId()))
                .body(toDTO(salvo));
    }

    /** Atualiza um cliente existente. O id da URL prevalece sobre o id do JSON. */
    @PutMapping("/{id}")
    public ClienteDTO atualizar(@PathVariable Long id, @Valid @RequestBody ClienteDTO dto) {
        dto.setId(id);
        return toDTO(controladorCliente.salvar(dto));
    }

    /** Remove um cliente, desde que ele nao tenha vendas registradas. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        controladorCliente.excluir(id);
        return ResponseEntity.noContent().build();
    }

    private ClienteDTO toDTO(Cliente cliente) {
        ClienteDTO dto = new ClienteDTO();
        dto.setId(cliente.getId());
        dto.setNome(cliente.getNome());
        dto.setCpf(cliente.getCpf());
        dto.setEmail(cliente.getEmail());
        dto.setTelefone(cliente.getTelefone());
        dto.setEndereco(cliente.getEndereco());
        return dto;
    }
}
