package br.pucminas.gcs.reservasalas.integration;

import static org.assertj.core.api.Assertions.assertThat;

import br.pucminas.gcs.reservasalas.domain.Reserva;
import br.pucminas.gcs.reservasalas.domain.Sala;
import br.pucminas.gcs.reservasalas.domain.StatusReserva;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReservaRepositoryIT extends IntegracaoBase {

    private Sala sala;
    private Reserva existente;

    @BeforeEach
    void preparar() {
        sala = novaSala(10);
        existente = novaReserva(sala, amanhaAs(10), amanhaAs(12));
    }

    @Test
    @DisplayName("Encontra sobreposição parcial e total")
    void encontraSobreposicao() {
        assertThat(sobrepostas(sala, amanhaAs(9), amanhaAs(11))).containsExactly(existente);
        assertThat(sobrepostas(sala, amanhaAs(11), amanhaAs(13))).containsExactly(existente);
        assertThat(sobrepostas(sala, amanhaAs(9), amanhaAs(13))).containsExactly(existente);
        assertThat(sobrepostas(sala, amanhaAs(10), amanhaAs(12))).containsExactly(existente);
    }

    @Test
    @DisplayName("Intervalo semiaberto: reservas adjacentes não se sobrepõem")
    void ignoraAdjacentes() {
        assertThat(sobrepostas(sala, amanhaAs(8), amanhaAs(10))).isEmpty();
        assertThat(sobrepostas(sala, amanhaAs(12), amanhaAs(14))).isEmpty();
    }

    @Test
    @DisplayName("Ignora reservas canceladas")
    void ignoraCanceladas() {
        existente.cancelar();
        reservas.saveAndFlush(existente);

        assertThat(sobrepostas(sala, amanhaAs(10), amanhaAs(12))).isEmpty();
    }

    @Test
    @DisplayName("Ignora reservas de outra sala")
    void ignoraOutraSala() {
        assertThat(sobrepostas(novaSala(10), amanhaAs(10), amanhaAs(12))).isEmpty();
    }

    private List<Reserva> sobrepostas(Sala alvo, LocalDateTime inicio, LocalDateTime fim) {
        return reservas.findBySalaIdAndStatusAndInicioLessThanAndFimGreaterThan(
                alvo.getId(), StatusReserva.ATIVA, fim, inicio);
    }
}
