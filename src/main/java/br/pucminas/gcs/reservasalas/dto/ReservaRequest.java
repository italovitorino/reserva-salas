package br.pucminas.gcs.reservasalas.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ReservaRequest(
        @NotNull(message = "é obrigatório") Long salaId,
        @NotNull(message = "é obrigatório") Long usuarioId,
        @NotNull(message = "é obrigatório") LocalDateTime inicio,
        @NotNull(message = "é obrigatório") LocalDateTime fim,
        @NotNull(message = "é obrigatório") Integer participantes) {
}
