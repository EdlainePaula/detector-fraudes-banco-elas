package br.com.bancoelas.dto;

/**
 * Resposta devolvida pela assistente Elô para uma conversa.
 */
public record ChatResponse(
        String conversaId,
        String resposta
) {
}
