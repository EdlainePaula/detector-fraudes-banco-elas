package br.com.bancoelas.controller;

import br.com.bancoelas.dto.ContaRequest;
import br.com.bancoelas.dto.ContaResponse;
import br.com.bancoelas.dto.StatusContaRequest;
import br.com.bancoelas.service.ContaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * MOLDE de controller: só recebe, valida (@Valid) e repassa para o service.
 * Nada de regra de negócio aqui.
 */
@RestController
@RequestMapping("/api/contas")
@Tag(name = "Contas", description = "Cadastro e situação das contas do Banco Elas")
public class ContaController {

    private final ContaService contaService;

    public ContaController(ContaService contaService) {
        this.contaService = contaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Abrir uma nova conta")
    public ContaResponse criar(@RequestBody @Valid ContaRequest request) {
        return contaService.criar(request);
    }

    @GetMapping
    @Operation(summary = "Listar todas as contas")
    public List<ContaResponse> listar() {
        return contaService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar conta pelo id")
    public ContaResponse buscarPorId(@PathVariable Long id) {
        return contaService.buscarPorId(id);
    }

    @GetMapping("/numero/{numero}")
    @Operation(summary = "Buscar conta pelo número")
    public ContaResponse buscarPorNumero(@PathVariable String numero) {
        return contaService.buscarPorNumero(numero);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Bloquear ou desbloquear uma conta")
    public ContaResponse alterarStatus(@PathVariable Long id, @RequestBody @Valid StatusContaRequest request) {
        return contaService.alterarStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Encerrar uma conta (só com saldo zerado)")
    public void encerrar(@PathVariable Long id) {
        contaService.encerrar(id);
    }
}
