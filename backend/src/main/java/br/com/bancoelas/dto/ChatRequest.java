package br.com.bancoelas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Dados de entrada para enviar uma mensagem à assistente Elô.
 */
public record ChatRequest(

        @Schema(example = "conversa-1")
        @NotBlank(message = "O identificador da conversa é obrigatório")
        String conversaId,

        @Schema(example = "Olá Elô, o que é o golpe do falso parente?")
        @NotBlank(message = "A mensagem é obrigatória")
        String mensagem
) {
}
