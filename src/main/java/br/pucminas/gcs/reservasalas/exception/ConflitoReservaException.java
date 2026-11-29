package br.pucminas.gcs.reservasalas.exception;

public class ConflitoReservaException extends RuntimeException {

    public ConflitoReservaException(String mensagem) {
        super(mensagem);
    }
}
