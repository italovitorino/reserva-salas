package br.pucminas.gcs.reservasalas.dto;

import br.pucminas.gcs.reservasalas.domain.Usuario;

public record UsuarioResponse(Long id, String nome, String email) {

    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail());
    }
}
