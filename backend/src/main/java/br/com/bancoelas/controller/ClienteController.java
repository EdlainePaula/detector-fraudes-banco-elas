package br.com.bancoelas.controller;

import br.com.bancoelas.dto.ClienteRequestDTO;
import br.com.bancoelas.model.Cliente;
import br.com.bancoelas.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
    private final ClienteService service;
    public ClienteController(ClienteService service) { this.service = service; }

    @PostMapping
    public Cliente criar(@Valid @RequestBody ClienteRequestDTO dto) { return service.criar(dto); }

    @GetMapping
    public List<Cliente> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public Cliente buscar(@PathVariable Long id) { return service.buscarPorId(id); }
}
