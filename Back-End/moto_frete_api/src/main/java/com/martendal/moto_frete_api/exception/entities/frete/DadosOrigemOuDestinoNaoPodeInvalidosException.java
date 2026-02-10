package com.martendal.moto_frete_api.exception.entities.frete;

public class DadosOrigemOuDestinoNaoPodeInvalidosException extends RuntimeException{
    public DadosOrigemOuDestinoNaoPodeInvalidosException() {
    }

    public DadosOrigemOuDestinoNaoPodeInvalidosException(String message) {
        super(message);
    }
}
