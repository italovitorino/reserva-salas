package br.pucminas.gcs.reservasalas.unit;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.pucminas.gcs.reservasalas.domain.Reserva;
import br.pucminas.gcs.reservasalas.domain.Sala;
import br.pucminas.gcs.reservasalas.domain.Usuario;
import br.pucminas.gcs.reservasalas.domain.ValidadorReserva;
import br.pucminas.gcs.reservasalas.exception.ConflitoReservaException;
import br.pucminas.gcs.reservasalas.exception.RegraNegocioException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorReservaTest {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
    private static final LocalDate AMANHA = LocalDate.of(2030, 1, 11);
    private static final LocalDateTime AGORA = LocalDateTime.of(2030, 1, 10, 12, 0);

    private ValidadorReserva validador;
    private Sala sala;

    @BeforeEach
    void preparar() {
        validador = new ValidadorReserva(Clock.fixed(AGORA.atZone(ZONA).toInstant(), ZONA));
        sala = new Sala("Sala A", 10);
    }

    @Test
    @DisplayName("Aceita uma reserva que respeita todas as regras")
    void aceitaReservaValida() {
        assertThatCode(() -> validar(as(10, 0), as(11, 0), 5)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("RN01: recusa fim anterior ao início")
    void rn01RecusaFimAnteriorAoInicio() {
        assertRegra("RN01", as(11, 0), as(10, 0), 5);
    }

    @Test
    @DisplayName("RN01: recusa fim igual ao início")
    void rn01RecusaFimIgualAoInicio() {
        assertRegra("RN01", as(10, 0), as(10, 0), 5);
    }

    @Test
    @DisplayName("RN02: recusa duração menor que 30 minutos")
    void rn02RecusaDuracaoCurta() {
        assertRegra("RN02", as(10, 0), as(10, 29), 5);
    }

    @Test
    @DisplayName("RN02: recusa duração maior que 4 horas")
    void rn02RecusaDuracaoLonga() {
        assertRegra("RN02", as(10, 0), as(14, 1), 5);
    }

    @Test
    @DisplayName("RN02: aceita exatamente 30 minutos e exatamente 4 horas")
    void rn02AceitaLimites() {
        assertThatCode(() -> validar(as(10, 0), as(10, 30), 5)).doesNotThrowAnyException();
        assertThatCode(() -> validar(as(10, 0), as(14, 0), 5)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("RN03: recusa início antes das 07:00")
    void rn03RecusaAntesDaAbertura() {
        assertRegra("RN03", as(6, 59), as(8, 0), 5);
    }

    @Test
    @DisplayName("RN03: recusa fim depois das 22:00")
    void rn03RecusaDepoisDoFechamento() {
        assertRegra("RN03", as(21, 0), as(22, 1), 5);
    }

    @Test
    @DisplayName("RN03: recusa reserva que atravessa a meia-noite")
    void rn03RecusaDiasDiferentes() {
        assertRegra("RN03", as(21, 0), as(21, 0).plusHours(4), 5);
    }

    @Test
    @DisplayName("RN03: aceita os limites 07:00 e 22:00")
    void rn03AceitaLimites() {
        assertThatCode(() -> validar(as(7, 0), as(8, 0), 5)).doesNotThrowAnyException();
        assertThatCode(() -> validar(as(21, 0), as(22, 0), 5)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("RN04: recusa reserva no passado")
    void rn04RecusaPassado() {
        assertRegra("RN04", AGORA.minusMinutes(1), AGORA.plusHours(1), 5);
    }

    @Test
    @DisplayName("RN05: recusa zero participantes")
    void rn05RecusaZeroParticipantes() {
        assertRegra("RN05", as(10, 0), as(11, 0), 0);
    }

    @Test
    @DisplayName("RN05: recusa participantes acima da capacidade")
    void rn05RecusaAcimaDaCapacidade() {
        assertRegra("RN05", as(10, 0), as(11, 0), 11);
    }

    @Test
    @DisplayName("RN05: aceita participantes iguais à capacidade")
    void rn05AceitaCapacidadeMaxima() {
        assertThatCode(() -> validar(as(10, 0), as(11, 0), 10)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("RN06: recusa sala inativa")
    void rn06RecusaSalaInativa() {
        sala.desativar();
        assertRegra("RN06", as(10, 0), as(11, 0), 5);
    }

    @Test
    @DisplayName("RN07: recusa sobreposição com reserva ativa")
    void rn07RecusaSobreposicao() {
        Reserva existente = reserva(as(9, 0), as(10, 30));
        assertThatThrownBy(() -> validar(as(10, 0), as(11, 0), 5, existente))
                .isInstanceOf(ConflitoReservaException.class)
                .hasMessageContaining("RN07");
    }

    @Test
    @DisplayName("RN07: intervalo semiaberto, uma reserva que encosta em outra não conflita")
    void rn07AceitaReservasAdjacentes() {
        Reserva anterior = reserva(as(9, 0), as(10, 0));
        Reserva posterior = reserva(as(11, 0), as(12, 0));
        assertThatCode(() -> validar(as(10, 0), as(11, 0), 5, anterior, posterior)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("RN07: reserva cancelada não gera conflito")
    void rn07IgnoraCanceladas() {
        Reserva cancelada = reserva(as(10, 0), as(11, 0));
        cancelada.cancelar();
        assertThatCode(() -> validar(as(10, 0), as(11, 0), 5, cancelada)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("RN08: aceita cancelar reserva ativa e futura")
    void rn08AceitaCancelamento() {
        assertThatCode(() -> validador.validarCancelamento(reserva(as(10, 0), as(11, 0)))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("RN08: recusa cancelar reserva já cancelada")
    void rn08RecusaJaCancelada() {
        Reserva cancelada = reserva(as(10, 0), as(11, 0));
        cancelada.cancelar();
        assertThatThrownBy(() -> validador.validarCancelamento(cancelada))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN08");
    }

    @Test
    @DisplayName("RN08: recusa cancelar reserva que já começou")
    void rn08RecusaReservaIniciada() {
        Reserva iniciada = reserva(AGORA, AGORA.plusHours(1));
        assertThatThrownBy(() -> validador.validarCancelamento(iniciada))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN08");
    }

    private void assertRegra(String regra, LocalDateTime inicio, LocalDateTime fim, int participantes) {
        assertThatThrownBy(() -> validar(inicio, fim, participantes))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining(regra);
    }

    private void validar(LocalDateTime inicio, LocalDateTime fim, int participantes, Reserva... existentes) {
        validador.validarNovaReserva(sala, inicio, fim, participantes, List.of(existentes));
    }

    private Reserva reserva(LocalDateTime inicio, LocalDateTime fim) {
        return new Reserva(sala, new Usuario("Ana", "ana@teste.br"), inicio, fim, 5, AGORA);
    }

    private static LocalDateTime as(int hora, int minuto) {
        return AMANHA.atTime(hora, minuto);
    }
}
