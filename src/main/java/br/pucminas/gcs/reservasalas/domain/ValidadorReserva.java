package br.pucminas.gcs.reservasalas.domain;

import br.pucminas.gcs.reservasalas.exception.ConflitoReservaException;
import br.pucminas.gcs.reservasalas.exception.RegraNegocioException;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collection;

/** Regras de negócio da reserva. Classe pura: não depende do Spring nem do banco. */
public class ValidadorReserva {

    static final Duration DURACAO_MINIMA = Duration.ofMinutes(30);
    static final Duration DURACAO_MAXIMA = Duration.ofHours(4);
    static final LocalTime ABERTURA = LocalTime.of(7, 0);
    static final LocalTime FECHAMENTO = LocalTime.of(22, 0);

    private final Clock clock;

    public ValidadorReserva(Clock clock) {
        this.clock = clock;
    }

    /** Aplica as regras RN01 a RN07 a uma nova reserva. */
    public void validarNovaReserva(Sala sala, LocalDateTime inicio, LocalDateTime fim, int participantes,
                                   Collection<Reserva> reservasDaSala) {
        validarOrdem(inicio, fim);
        validarDuracao(inicio, fim);
        validarHorarioFuncionamento(inicio, fim);
        validarNaoPassado(inicio);
        validarCapacidade(sala, participantes);
        validarSalaAtiva(sala);
        validarSobreposicao(inicio, fim, reservasDaSala);
    }

    /** RN01: o fim deve ser posterior ao início. */
    public void validarOrdem(LocalDateTime inicio, LocalDateTime fim) {
        if (!fim.isAfter(inicio)) {
            throw new RegraNegocioException("RN01: o fim da reserva deve ser posterior ao início");
        }
    }

    /** RN02: duração entre 30 minutos e 4 horas. */
    public void validarDuracao(LocalDateTime inicio, LocalDateTime fim) {
        Duration duracao = Duration.between(inicio, fim);
        if (duracao.compareTo(DURACAO_MINIMA) < 0 || duracao.compareTo(DURACAO_MAXIMA) > 0) {
            throw new RegraNegocioException("RN02: a reserva deve durar entre 30 minutos e 4 horas");
        }
    }

    /** RN03: entre 07:00 e 22:00, no mesmo dia. */
    public void validarHorarioFuncionamento(LocalDateTime inicio, LocalDateTime fim) {
        boolean mesmoDia = inicio.toLocalDate().equals(fim.toLocalDate());
        if (!mesmoDia || inicio.toLocalTime().isBefore(ABERTURA) || fim.toLocalTime().isAfter(FECHAMENTO)) {
            throw new RegraNegocioException("RN03: a reserva deve ficar entre 07:00 e 22:00 do mesmo dia");
        }
    }

    /** RN04: não é permitido reservar no passado. */
    public void validarNaoPassado(LocalDateTime inicio) {
        if (inicio.isBefore(LocalDateTime.now(clock))) {
            throw new RegraNegocioException("RN04: não é permitido reservar no passado");
        }
    }

    /** RN05: participantes entre 1 e a capacidade da sala. */
    public void validarCapacidade(Sala sala, int participantes) {
        if (!sala.comporta(participantes)) {
            throw new RegraNegocioException(
                    "RN05: o número de participantes deve estar entre 1 e %d".formatted(sala.getCapacidade()));
        }
    }

    /** RN06: a sala precisa estar ativa. */
    public void validarSalaAtiva(Sala sala) {
        if (!sala.isAtiva()) {
            throw new RegraNegocioException("RN06: a sala está inativa");
        }
    }

    /** RN07: não pode sobrepor outra reserva ativa da mesma sala. */
    public void validarSobreposicao(LocalDateTime inicio, LocalDateTime fim, Collection<Reserva> reservasDaSala) {
        boolean conflito = reservasDaSala.stream()
                .anyMatch(reserva -> reserva.estaAtiva() && reserva.sobrepoe(inicio, fim));
        if (conflito) {
            throw new ConflitoReservaException("RN07: já existe uma reserva ativa para a sala neste horário");
        }
    }

    /** RN08: só é possível cancelar reservas ativas e futuras. */
    public void validarCancelamento(Reserva reserva) {
        if (!reserva.estaAtiva()) {
            throw new RegraNegocioException("RN08: a reserva já está cancelada");
        }
        if (!reserva.getInicio().isAfter(LocalDateTime.now(clock))) {
            throw new RegraNegocioException("RN08: só é possível cancelar reservas futuras");
        }
    }
}
