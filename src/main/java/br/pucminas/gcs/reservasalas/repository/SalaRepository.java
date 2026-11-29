package br.pucminas.gcs.reservasalas.repository;

import br.pucminas.gcs.reservasalas.domain.Sala;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface SalaRepository extends JpaRepository<Sala, Long> {

    boolean existsByNome(String nome);

    /** Bloqueia a sala durante a transação para que reservas simultâneas não se sobreponham. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Sala s where s.id = :id")
    Optional<Sala> buscarComBloqueio(Long id);
}
