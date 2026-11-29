package br.pucminas.gcs.reservasalas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank(message = "é obrigatório") @Size(max = 255, message = "deve ter no máximo 255 caracteres") String nome,
        @NotBlank(message = "é obrigatório") @Email(message = "deve ser um email válido")
        @Size(max = 255, message = "deve ter no máximo 255 caracteres") String email) {
}
