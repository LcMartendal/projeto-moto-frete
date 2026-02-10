package com.martendal.moto_frete_api.exception.autenticacao;

public class SenhaIncorretaException extends RuntimeException{

    public SenhaIncorretaException() {
    }

    public SenhaIncorretaException(String message) {
        super(message);
    }
}
