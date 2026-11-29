package br.pucminas.gcs.reservasalas.controller;

import br.pucminas.gcs.reservasalas.dto.SalaRequest;
import br.pucminas.gcs.reservasalas.dto.SalaResponse;
import br.pucminas.gcs.reservasalas.service.SalaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/salas")
public class SalaController {

    private final SalaService service;

    public SalaController(SalaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SalaResponse criar(@Valid @RequestBody SalaRequest request) {
        return SalaResponse.de(service.criar(request));
    }

    @GetMapping
    public List<SalaResponse> listar() {
        return service.listar().stream().map(SalaResponse::de).toList();
    }

    @GetMapping("/{id}")
    public SalaResponse buscar(@PathVariable Long id) {
        return SalaResponse.de(service.buscar(id));
    }

    @PatchMapping("/{id}/desativar")
    public SalaResponse desativar(@PathVariable Long id) {
        return SalaResponse.de(service.desativar(id));
    }
}
