package br.pucminas.gcs.reservasalas.integration;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.pucminas.gcs.reservasalas.domain.Usuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UsuarioControllerIT extends IntegracaoBase {

    @Test
    @DisplayName("POST /api/usuarios cria o usuário (201)")
    void criaUsuario() throws Exception {
        String email = sufixo() + "@teste.br";
        postar("/api/usuarios", "{\"nome\":\"Ana\",\"email\":\"%s\"}".formatted(email))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    @DisplayName("POST /api/usuarios com email inválido devolve 400")
    void recusaEmailInvalido() throws Exception {
        postar("/api/usuarios", "{\"nome\":\"Ana\",\"email\":\"nao-e-email\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("email")));
    }

    @Test
    @DisplayName("RN09: POST /api/usuarios com email duplicado devolve 422")
    void recusaEmailDuplicado() throws Exception {
        Usuario existente = novoUsuario();
        postar("/api/usuarios", "{\"nome\":\"Outra Ana\",\"email\":\"%s\"}".formatted(existente.getEmail()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem", containsString("RN09")));
    }

    @Test
    @DisplayName("GET /api/usuarios/{id} devolve o usuário")
    void buscaUsuario() throws Exception {
        Usuario usuario = novoUsuario();
        mvc.perform(get("/api/usuarios/{id}", usuario.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(usuario.getEmail()));
    }

    @Test
    @DisplayName("GET /api/usuarios/{id} inexistente devolve 404")
    void usuarioInexistente() throws Exception {
        mvc.perform(get("/api/usuarios/999999")).andExpect(status().isNotFound());
    }
}
