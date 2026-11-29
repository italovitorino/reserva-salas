package br.pucminas.gcs.reservasalas.dto;

import br.pucminas.gcs.reservasalas.domain.Reserva;
import br.pucminas.gcs.reservasalas.domain.StatusReserva;
import java.time.LocalDateTime;

public record ReservaResponse(
        Long id,
        Long salaId,
        String salaNome,
        Long usuarioId,
        String usuarioNome,
        LocalDateTime inicio,
        LocalDateTime fim,
        int participantes,
        StatusReserva status,
        LocalDateTime criadaEm) {

    public static ReservaResponse de(Reserva reserva) {
        return new ReservaResponse(
                reserva.getId(),
                reserva.getSala().getId(),
                reserva.getSala().getNome(),
                reserva.getUsuario().getId(),
                reserva.getUsuario().getNome(),
                reserva.getInicio(),
                reserva.getFim(),
                reserva.getParticipantes(),
                reserva.getStatus(),
                reserva.getCriadaEm());
    }
}
