package br.uel.web;

public class ErroApiException extends RuntimeException {
    public ErroApiException(String mensagem) {
        super(mensagem);
    }
}