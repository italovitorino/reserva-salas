package br.pucminas.gcs.reservasalas.service;

import br.pucminas.gcs.reservasalas.domain.Reserva;
import br.pucminas.gcs.reservasalas.domain.Sala;
import br.pucminas.gcs.reservasalas.domain.StatusReserva;
import br.pucminas.gcs.reservasalas.domain.Usuario;
import br.pucminas.gcs.reservasalas.domain.ValidadorReserva;
import br.pucminas.gcs.reservasalas.dto.ReservaRequest;
import br.pucminas.gcs.reservasalas.exception.RecursoNaoEncontradoException;
import br.pucminas.gcs.reservasalas.repository.ReservaRepository;
import br.pucminas.gcs.reservasalas.repository.SalaRepository;
import br.pucminas.gcs.reservasalas.repository.UsuarioRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReservaService {

    private static final LocalDateTime INICIO_DOS_TEMPOS = LocalDate.of(1900, 1, 1).atStartOfDay();
    private static final LocalDateTime FIM_DOS_TEMPOS = LocalDate.of(9999, 1, 1).atStartOfDay();

    private final ReservaRepository reservas;
    private final SalaRepository salas;
    private final UsuarioRepository usuarios;
    private final ValidadorReserva validador;
    private final Clock clock;

    public ReservaService(ReservaRepository reservas, SalaRepository salas, UsuarioRepository usuarios,
                          ValidadorReserva validador, Clock clock) {
        this.reservas = reservas;
        this.salas = salas;
        this.usuarios = usuarios;
        this.validador = validador;
        this.clock = clock;
    }

    public Reserva criar(ReservaRequest request) {
        Sala sala = salas.buscarComBloqueio(request.salaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sala", request.salaId()));
        Usuario usuario = usuarios.findById(request.usuarioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", request.usuarioId()));

        List<Reserva> sobrepostas = reservas.findBySalaIdAndStatusAndInicioLessThanAndFimGreaterThan(
                sala.getId(), StatusReserva.ATIVA, request.fim(), request.inicio());
        validador.validarNovaReserva(sala, request.inicio(), request.fim(), request.participantes(), sobrepostas);

        return reservas.save(new Reserva(sala, usuario, request.inicio(), request.fim(),
                request.participantes(), LocalDateTime.now(clock)));
    }

    @Transactional(readOnly = true)
    public List<Reserva> listar(Long salaId, LocalDate data) {
        LocalDateTime de = data == null ? INICIO_DOS_TEMPOS : data.atStartOfDay();
        LocalDateTime ate = data == null ? FIM_DOS_TEMPOS : data.plusDays(1).atStartOfDay();
        return reservas.buscar(salaId, de, ate);
    }

    @Transactional(readOnly = true)
    public Reserva buscar(Long id) {
        return reservas.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Reserva", id));
    }

    public Reserva cancelar(Long id) {
        Reserva reserva = buscar(id);
        validador.validarCancelamento(reserva);
        reserva.cancelar();
        return reserva;
    }
}
