package br.pucminas.gcs.reservasalas.config;

import br.pucminas.gcs.reservasalas.domain.ValidadorReserva;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("America/Sao_Paulo"));
    }

    @Bean
    public ValidadorReserva validadorReserva(Clock clock) {
        return new ValidadorReserva(clock);
    }
}
