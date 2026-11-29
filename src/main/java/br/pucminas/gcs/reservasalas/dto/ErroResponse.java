package br.pucminas.gcs.reservasalas.dto;

import java.time.OffsetDateTime;

public record ErroResponse(OffsetDateTime timestamp, int status, String erro, String mensagem) {
}
