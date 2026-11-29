package br.pucminas.gcs.reservasalas.repository;

import br.pucminas.gcs.reservasalas.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmail(String email);
}
