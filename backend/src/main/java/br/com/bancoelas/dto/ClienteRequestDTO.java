package br.com.bancoelas.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ClienteRequestDTO(
    @NotBlank(message = "Nome é obrigatório") String nome,
    @Pattern(regexp = "\\d{11}", message = "CPF deve ter 11 dígitos") String cpf,
    @Email(message = "Email inválido") String email,
    LocalDate dataNascimento,
    String telefone
) {}
