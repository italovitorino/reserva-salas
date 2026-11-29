package br.pucminas.gcs.reservasalas.integration;

import br.pucminas.gcs.reservasalas.domain.Reserva;
import br.pucminas.gcs.reservasalas.domain.Sala;
import br.pucminas.gcs.reservasalas.domain.Usuario;
import br.pucminas.gcs.reservasalas.repository.ReservaRepository;
import br.pucminas.gcs.reservasalas.repository.SalaRepository;
import br.pucminas.gcs.reservasalas.repository.UsuarioRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

/** Contexto Spring completo + H2. Cada teste roda em uma transação desfeita ao final. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class IntegracaoBase {

    @Autowired
    protected MockMvc mvc;
    @Autowired
    protected SalaRepository salas;
    @Autowired
    protected UsuarioRepository usuarios;
    @Autowired
    protected ReservaRepository reservas;
    @Autowired
    protected Clock clock;

    protected Sala novaSala(int capacidade) {
        return salas.saveAndFlush(new Sala("Sala " + sufixo(), capacidade));
    }

    protected Usuario novoUsuario() {
        return usuarios.saveAndFlush(new Usuario("Ana", sufixo() + "@teste.br"));
    }

    protected Reserva novaReserva(Sala sala, LocalDateTime inicio, LocalDateTime fim) {
        return reservas.saveAndFlush(new Reserva(sala, novoUsuario(), inicio, fim, 2, LocalDateTime.now(clock)));
    }

    protected LocalDateTime amanhaAs(int hora) {
        return LocalDate.now(clock).plusDays(1).atTime(hora, 0);
    }

    protected ResultActions postar(String url, String json) throws Exception {
        return mvc.perform(MockMvcRequestBuilders.post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    protected static String sufixo() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
