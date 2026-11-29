package br.pucminas.gcs.reservasalas.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.pucminas.gcs.reservasalas.domain.Reserva;
import br.pucminas.gcs.reservasalas.domain.Sala;
import br.pucminas.gcs.reservasalas.domain.StatusReserva;
import br.pucminas.gcs.reservasalas.domain.Usuario;
import br.pucminas.gcs.reservasalas.domain.ValidadorReserva;
import br.pucminas.gcs.reservasalas.dto.ReservaRequest;
import br.pucminas.gcs.reservasalas.exception.ConflitoReservaException;
import br.pucminas.gcs.reservasalas.exception.RecursoNaoEncontradoException;
import br.pucminas.gcs.reservasalas.exception.RegraNegocioException;
import br.pucminas.gcs.reservasalas.repository.ReservaRepository;
import br.pucminas.gcs.reservasalas.repository.SalaRepository;
import br.pucminas.gcs.reservasalas.repository.UsuarioRepository;
import br.pucminas.gcs.reservasalas.service.ReservaService;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
    private static final LocalDateTime AGORA = LocalDateTime.of(2030, 1, 10, 12, 0);
    private static final LocalDateTime INICIO = LocalDateTime.of(2030, 1, 11, 10, 0);
    private static final LocalDateTime FIM = INICIO.plusHours(1);

    @Mock
    private ReservaRepository reservas;
    @Mock
    private SalaRepository salas;
    @Mock
    private UsuarioRepository usuarios;

    private ReservaService service;
    private final Sala sala = new Sala("Sala A", 10);
    private final Usuario usuario = new Usuario("Ana", "ana@teste.br");
    private final ReservaRequest request = new ReservaRequest(1L, 2L, INICIO, FIM, 5);

    @BeforeEach
    void preparar() {
        Clock clock = Clock.fixed(AGORA.atZone(ZONA).toInstant(), ZONA);
        service = new ReservaService(reservas, salas, usuarios, new ValidadorReserva(clock), clock);
    }

    @Test
    @DisplayName("Cria uma reserva ativa com sucesso")
    void criaComSucesso() {
        when(salas.buscarComBloqueio(1L)).thenReturn(Optional.of(sala));
        when(usuarios.findById(2L)).thenReturn(Optional.of(usuario));
        when(reservas.save(any(Reserva.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Reserva criada = service.criar(request);

        assertThat(criada.getStatus()).isEqualTo(StatusReserva.ATIVA);
        assertThat(criada.getSala()).isSameAs(sala);
        assertThat(criada.getUsuario()).isSameAs(usuario);
        assertThat(criada.getCriadaEm()).isEqualTo(AGORA);
    }

    @Test
    @DisplayName("Sala inexistente lança RecursoNaoEncontradoException (404)")
    void salaInexistente() {
        when(salas.buscarComBloqueio(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.criar(request))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Sala");
        verify(reservas, never()).save(any());
    }

    @Test
    @DisplayName("Usuário inexistente lança RecursoNaoEncontradoException (404)")
    void usuarioInexistente() {
        when(salas.buscarComBloqueio(1L)).thenReturn(Optional.of(sala));
        when(usuarios.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.criar(request))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Usuário");
    }

    @Test
    @DisplayName("Horário ocupado lança ConflitoReservaException (409)")
    void conflitoDeHorario() {
        when(salas.buscarComBloqueio(1L)).thenReturn(Optional.of(sala));
        when(usuarios.findById(2L)).thenReturn(Optional.of(usuario));
        when(reservas.findBySalaIdAndStatusAndInicioLessThanAndFimGreaterThan(
                sala.getId(), StatusReserva.ATIVA, FIM, INICIO)).thenReturn(List.of(reserva()));

        assertThatThrownBy(() -> service.criar(request)).isInstanceOf(ConflitoReservaException.class);
        verify(reservas, never()).save(any());
    }

    @Test
    @DisplayName("Cancela uma reserva ativa e futura")
    void cancelaComSucesso() {
        when(reservas.findById(7L)).thenReturn(Optional.of(reserva()));

        assertThat(service.cancelar(7L).getStatus()).isEqualTo(StatusReserva.CANCELADA);
    }

    @Test
    @DisplayName("Cancelar reserva já cancelada lança RegraNegocioException (422)")
    void cancelarJaCancelada() {
        Reserva cancelada = reserva();
        cancelada.cancelar();
        when(reservas.findById(7L)).thenReturn(Optional.of(cancelada));

        assertThatThrownBy(() -> service.cancelar(7L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN08");
    }

    @Test
    @DisplayName("Reserva inexistente lança RecursoNaoEncontradoException (404)")
    void buscaInexistente() {
        when(reservas.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(99L)).isInstanceOf(RecursoNaoEncontradoException.class);
    }

    private Reserva reserva() {
        return new Reserva(sala, usuario, INICIO, FIM, 5, AGORA);
    }
}
