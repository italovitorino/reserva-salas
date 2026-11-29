package br.pucminas.gcs.reservasalas.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.pucminas.gcs.reservasalas.domain.Sala;
import br.pucminas.gcs.reservasalas.dto.SalaRequest;
import br.pucminas.gcs.reservasalas.exception.RecursoNaoEncontradoException;
import br.pucminas.gcs.reservasalas.exception.RegraNegocioException;
import br.pucminas.gcs.reservasalas.repository.SalaRepository;
import br.pucminas.gcs.reservasalas.service.SalaService;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SalaServiceTest {

    @Mock
    private SalaRepository salas;
    @InjectMocks
    private SalaService service;

    @Test
    @DisplayName("Cria uma sala ativa")
    void criaSalaAtiva() {
        when(salas.save(any(Sala.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Sala sala = service.criar(new SalaRequest(" Sala A ", 10));

        assertThat(sala.getNome()).isEqualTo("Sala A");
        assertThat(sala.getCapacidade()).isEqualTo(10);
        assertThat(sala.isAtiva()).isTrue();
    }

    @Test
    @DisplayName("Recusa nome de sala duplicado")
    void recusaNomeDuplicado() {
        when(salas.existsByNome("Sala A")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(new SalaRequest("Sala A", 10)))
                .isInstanceOf(RegraNegocioException.class);
        verify(salas, never()).save(any());
    }

    @Test
    @DisplayName("Desativa uma sala existente")
    void desativaSala() {
        when(salas.findById(1L)).thenReturn(Optional.of(new Sala("Sala A", 10)));

        assertThat(service.desativar(1L).isAtiva()).isFalse();
    }

    @Test
    @DisplayName("Sala inexistente lança RecursoNaoEncontradoException")
    void salaInexistente() {
        when(salas.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(99L)).isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
