package br.pucminas.gcs.reservasalas.repository;

import br.pucminas.gcs.reservasalas.domain.Reserva;
import br.pucminas.gcs.reservasalas.domain.StatusReserva;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /** Reservas da sala que se sobrepõem ao intervalo semiaberto [inicio, fim). Atenção à ordem: fim, inicio. */
    List<Reserva> findBySalaIdAndStatusAndInicioLessThanAndFimGreaterThan(
            Long salaId, StatusReserva status, LocalDateTime fim, LocalDateTime inicio);

    @Query("""
            select r from Reserva r
            where (:salaId is null or r.sala.id = :salaId)
              and r.inicio >= :de and r.inicio < :ate
            order by r.inicio, r.id
            """)
    List<Reserva> buscar(Long salaId, LocalDateTime de, LocalDateTime ate);
}
