package br.pucminas.gcs.reservasalas.service;

import br.pucminas.gcs.reservasalas.domain.Usuario;
import br.pucminas.gcs.reservasalas.dto.UsuarioRequest;
import br.pucminas.gcs.reservasalas.exception.RecursoNaoEncontradoException;
import br.pucminas.gcs.reservasalas.exception.RegraNegocioException;
import br.pucminas.gcs.reservasalas.repository.UsuarioRepository;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarios;

    public UsuarioService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    /** RN09: o email do usuário é único (sem diferenciar maiúsculas de minúsculas). */
    public Usuario criar(UsuarioRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (usuarios.existsByEmail(email)) {
            throw new RegraNegocioException("RN09: já existe um usuário com o email " + email);
        }
        return usuarios.save(new Usuario(request.nome().strip(), email));
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", id));
    }
}
