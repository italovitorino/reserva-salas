package br.pucminas.gcs.reservasalas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SalaRequest(
        @NotBlank(message = "é obrigatório") @Size(max = 255, message = "deve ter no máximo 255 caracteres") String nome,
        @NotNull(message = "é obrigatória") @Positive(message = "deve ser maior que zero") Integer capacidade) {
}
