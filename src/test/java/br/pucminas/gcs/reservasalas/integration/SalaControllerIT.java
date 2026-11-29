package br.pucminas.gcs.reservasalas.integration;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.pucminas.gcs.reservasalas.domain.Sala;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SalaControllerIT extends IntegracaoBase {

    @Test
    @DisplayName("POST /api/salas cria a sala (201)")
    void criaSala() throws Exception {
        String nome = "Sala " + sufixo();
        postar("/api/salas", "{\"nome\":\"%s\",\"capacidade\":20}".formatted(nome))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value(nome))
                .andExpect(jsonPath("$.capacidade").value(20))
                .andExpect(jsonPath("$.ativa").value(true));
    }

    @Test
    @DisplayName("POST /api/salas com dados inválidos devolve 400 no formato de erro")
    void recusaDadosInvalidos() throws Exception {
        postar("/api/salas", "{\"nome\":\"\",\"capacidade\":0}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").isNotEmpty())
                .andExpect(jsonPath("$.mensagem", containsString("capacidade")));
    }

    @Test
    @DisplayName("POST /api/salas com nome duplicado devolve 422")
    void recusaNomeDuplicado() throws Exception {
        Sala sala = novaSala(10);
        postar("/api/salas", "{\"nome\":\"%s\",\"capacidade\":20}".formatted(sala.getNome()))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("GET /api/salas lista as salas cadastradas")
    void listaSalas() throws Exception {
        Sala sala = novaSala(10);
        mvc.perform(get("/api/salas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nome", hasItem(sala.getNome())));
    }

    @Test
    @DisplayName("GET /api/salas/{id} devolve a sala")
    void buscaSala() throws Exception {
        Sala sala = novaSala(10);
        mvc.perform(get("/api/salas/{id}", sala.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value(sala.getNome()));
    }

    @Test
    @DisplayName("GET /api/salas/{id} inexistente devolve 404")
    void salaInexistente() throws Exception {
        mvc.perform(get("/api/salas/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("GET /api/salas/{id} com id não numérico devolve 400")
    void idInvalido() throws Exception {
        mvc.perform(get("/api/salas/abc")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PATCH /api/salas/{id}/desativar desativa a sala")
    void desativaSala() throws Exception {
        Sala sala = novaSala(10);
        mvc.perform(patch("/api/salas/{id}/desativar", sala.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativa").value(false));
    }
}
