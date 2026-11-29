package br.pucminas.gcs.reservasalas.dto;

import br.pucminas.gcs.reservasalas.domain.Sala;

public record SalaResponse(Long id, String nome, int capacidade, boolean ativa) {

    public static SalaResponse de(Sala sala) {
        return new SalaResponse(sala.getId(), sala.getNome(), sala.getCapacidade(), sala.isAtiva());
    }
}
