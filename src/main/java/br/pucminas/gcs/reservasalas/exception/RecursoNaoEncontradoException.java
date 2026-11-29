package br.pucminas.gcs.reservasalas.exception;

public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso, Long id) {
        super("%s não encontrado(a): id %d".formatted(recurso, id));
    }
}
