package br.com.bancoelas.dto;

import br.com.bancoelas.model.StatusConta;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record StatusContaRequest(

        @Schema(example = "BLOQUEADA")
        @NotNull(message = "O novo status é obrigatório (ATIVA ou BLOQUEADA)")
        StatusConta status
) {
}
