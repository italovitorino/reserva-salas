package br.pucminas.gcs.reservasalas.service;

import br.pucminas.gcs.reservasalas.domain.Sala;
import br.pucminas.gcs.reservasalas.dto.SalaRequest;
import br.pucminas.gcs.reservasalas.exception.RecursoNaoEncontradoException;
import br.pucminas.gcs.reservasalas.exception.RegraNegocioException;
import br.pucminas.gcs.reservasalas.repository.SalaRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SalaService {

    private final SalaRepository salas;

    public SalaService(SalaRepository salas) {
        this.salas = salas;
    }

    public Sala criar(SalaRequest request) {
        String nome = request.nome().strip();
        if (salas.existsByNome(nome)) {
            throw new RegraNegocioException("Já existe uma sala com o nome " + nome);
        }
        return salas.save(new Sala(nome, request.capacidade()));
    }

    @Transactional(readOnly = true)
    public List<Sala> listar() {
        return salas.findAll(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public Sala buscar(Long id) {
        return salas.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Sala", id));
    }

    public Sala desativar(Long id) {
        Sala sala = buscar(id);
        sala.desativar();
        return sala;
    }
}
