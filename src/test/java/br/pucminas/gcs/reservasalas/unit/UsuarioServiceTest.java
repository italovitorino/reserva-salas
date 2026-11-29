package br.pucminas.gcs.reservasalas.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.pucminas.gcs.reservasalas.domain.Usuario;
import br.pucminas.gcs.reservasalas.dto.UsuarioRequest;
import br.pucminas.gcs.reservasalas.exception.RecursoNaoEncontradoException;
import br.pucminas.gcs.reservasalas.exception.RegraNegocioException;
import br.pucminas.gcs.reservasalas.repository.UsuarioRepository;
import br.pucminas.gcs.reservasalas.service.UsuarioService;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarios;
    @InjectMocks
    private UsuarioService service;

    @Test
    @DisplayName("Cria um usuário com email normalizado em minúsculas")
    void criaUsuario() {
        when(usuarios.save(any(Usuario.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Usuario usuario = service.criar(new UsuarioRequest("Ana", "Ana@Teste.br"));

        assertThat(usuario.getNome()).isEqualTo("Ana");
        assertThat(usuario.getEmail()).isEqualTo("ana@teste.br");
    }

    @Test
    @DisplayName("RN09: recusa email duplicado")
    void rn09RecusaEmailDuplicado() {
        when(usuarios.existsByEmail("ana@teste.br")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(new UsuarioRequest("Ana", "ANA@teste.br")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN09");
        verify(usuarios, never()).save(any());
    }

    @Test
    @DisplayName("Usuário inexistente lança RecursoNaoEncontradoException")
    void usuarioInexistente() {
        when(usuarios.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(99L)).isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
