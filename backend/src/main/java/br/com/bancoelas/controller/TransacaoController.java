package br.com.bancoelas.controller;

import br.com.bancoelas.dto.TransacaoRequestDTO;
import br.com.bancoelas.model.Transacao;
import br.com.bancoelas.service.TransacaoService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transacoes")
public class TransacaoController {
    private final TransacaoService service;
    public TransacaoController(TransacaoService service) { this.service = service; }

    @PostMapping("/pix")
    public Transacao pix(@RequestBody TransacaoRequestDTO dto) { return service.pix(dto); }

    @PostMapping("/ted")
    public Transacao ted(@RequestBody TransacaoRequestDTO dto) { return service.ted(dto); }

    @PostMapping("/deposito")
    public Transacao deposito(@RequestBody TransacaoRequestDTO dto) { return service.deposito(dto); }

    @PostMapping("/saque")
    public Transacao saque(@RequestBody TransacaoRequestDTO dto) { return service.saque(dto); }

    @GetMapping("/retidas")
    public List<Transacao> retidas() { return service.listarRetidas(); }
}
