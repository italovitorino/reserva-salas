package br.pucminas.gcs.reservasalas.integration;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.pucminas.gcs.reservasalas.domain.Reserva;
import br.pucminas.gcs.reservasalas.domain.Sala;
import br.pucminas.gcs.reservasalas.domain.Usuario;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReservaControllerIT extends IntegracaoBase {

    private Sala sala;
    private Usuario usuario;

    @BeforeEach
    void preparar() {
        sala = novaSala(10);
        usuario = novoUsuario();
    }

    @Test
    @DisplayName("Fluxo completo: cria (201), consulta (200), lista (200) e cancela (200)")
    void fluxoCompleto() throws Exception {
        String corpo = postar("/api/reservas", json(sala.getId(), amanhaAs(10), amanhaAs(11), 5))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ATIVA"))
                .andExpect(jsonPath("$.salaId").value(sala.getId()))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(corpo, "$.id");

        mvc.perform(get("/api/reservas/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.participantes").value(5));
        mvc.perform(get("/api/reservas").param("salaId", sala.getId().toString())
                        .param("data", amanhaAs(10).toLocalDate().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(patch("/api/reservas/{id}/cancelar", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADA"));
    }

    @Test
    @DisplayName("Lista filtra por data")
    void filtraPorData() throws Exception {
        novaReserva(sala, amanhaAs(10), amanhaAs(11));
        mvc.perform(get("/api/reservas").param("salaId", sala.getId().toString())
                        .param("data", amanhaAs(10).toLocalDate().plusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Corpo sem campos obrigatórios devolve 400")
    void camposObrigatorios() throws Exception {
        postar("/api/reservas", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("salaId")));
    }

    @Test
    @DisplayName("JSON malformado devolve 400")
    void jsonMalformado() throws Exception {
        postar("/api/reservas", "{\"inicio\":\"ontem\"}").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Sala inexistente devolve 404")
    void salaInexistente() throws Exception {
        postar("/api/reservas", json(999999L, amanhaAs(10), amanhaAs(11), 5)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("RN07: horário ocupado devolve 409 no formato de erro")
    void conflito() throws Exception {
        novaReserva(sala, amanhaAs(10), amanhaAs(12));
        postar("/api/reservas", json(sala.getId(), amanhaAs(11), amanhaAs(13), 5))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.erro").value("Conflito de reserva"))
                .andExpect(jsonPath("$.mensagem", containsString("RN07")));
    }

    @Test
    @DisplayName("RN07: reserva adjacente é aceita (201)")
    void adjacenteAceita() throws Exception {
        novaReserva(sala, amanhaAs(9), amanhaAs(10));
        postar("/api/reservas", json(sala.getId(), amanhaAs(10), amanhaAs(11), 5)).andExpect(status().isCreated());
    }

    @Test
    @DisplayName("RN05: participantes acima da capacidade devolve 422")
    void capacidadeExcedida() throws Exception {
        postar("/api/reservas", json(sala.getId(), amanhaAs(10), amanhaAs(11), 11))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.mensagem", containsString("RN05")));
    }

    @Test
    @DisplayName("RN06: sala inativa devolve 422")
    void salaInativa() throws Exception {
        sala.desativar();
        salas.saveAndFlush(sala);
        postar("/api/reservas", json(sala.getId(), amanhaAs(10), amanhaAs(11), 5))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem", containsString("RN06")));
    }

    @Test
    @DisplayName("RN08: cancelar duas vezes devolve 422")
    void cancelarDuasVezes() throws Exception {
        Reserva reserva = novaReserva(sala, amanhaAs(10), amanhaAs(11));
        mvc.perform(patch("/api/reservas/{id}/cancelar", reserva.getId())).andExpect(status().isOk());
        mvc.perform(patch("/api/reservas/{id}/cancelar", reserva.getId()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem", containsString("RN08")));
    }

    private String json(Long salaId, LocalDateTime inicio, LocalDateTime fim, int participantes) {
        return """
                {"salaId":%d,"usuarioId":%d,"inicio":"%s","fim":"%s","participantes":%d}
                """.formatted(salaId, usuario.getId(), inicio, fim, participantes);
    }
}
