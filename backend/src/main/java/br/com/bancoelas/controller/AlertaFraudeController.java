package br.com.bancoelas.controller;

import br.com.bancoelas.dto.AlertaFraudeResponse;
import br.com.bancoelas.model.StatusAlerta;
import br.com.bancoelas.service.AlertaFraudeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alertas")
public class AlertaFraudeController {

    private final AlertaFraudeService service;

    public AlertaFraudeController(AlertaFraudeService service) {
        this.service = service;
    }

    @GetMapping
    public List<AlertaFraudeResponse> listar(@RequestParam(required = false) StatusAlerta status) {
        return service.listar(status).stream()
                .map(AlertaFraudeResponse::de)
                .toList();
    }

    @GetMapping("/{id}")
    public AlertaFraudeResponse buscar(@PathVariable Long id) {
        return AlertaFraudeResponse.de(service.buscar(id));
    }

    @PostMapping("/{id}/confirmar")
    public AlertaFraudeResponse confirmar(@PathVariable Long id) {
        return AlertaFraudeResponse.de(service.confirmarFraude(id));
    }

    @PostMapping("/{id}/liberar")
    public AlertaFraudeResponse liberar(@PathVariable Long id) {
        return AlertaFraudeResponse.de(service.liberarTransacao(id));
    }
}