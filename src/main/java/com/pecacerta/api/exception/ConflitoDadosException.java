package com.pecacerta.api.exception;

public class ConflitoDadosException extends RuntimeException {
    public ConflitoDadosException(String mensagem) {
        super(mensagem);
    }
}