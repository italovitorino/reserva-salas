package br.pucminas.gcs.reservasalas.config;

import br.pucminas.gcs.reservasalas.domain.Sala;
import br.pucminas.gcs.reservasalas.domain.Usuario;
import br.pucminas.gcs.reservasalas.repository.SalaRepository;
import br.pucminas.gcs.reservasalas.repository.UsuarioRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Cria dados de exemplo para a demonstração. */
@Component
public class DadosIniciais implements CommandLineRunner {

    private final SalaRepository salas;
    private final UsuarioRepository usuarios;

    public DadosIniciais(SalaRepository salas, UsuarioRepository usuarios) {
        this.salas = salas;
        this.usuarios = usuarios;
    }

    @Override
    public void run(String... args) {
        if (salas.count() == 0) {
            salas.saveAll(List.of(
                    new Sala("Sala 101", 10),
                    new Sala("Laboratório 1", 30),
                    new Sala("Auditório", 100)));
        }
        if (usuarios.count() == 0) {
            usuarios.save(new Usuario("Usuário Exemplo", "exemplo@pucminas.br"));
        }
    }
}
