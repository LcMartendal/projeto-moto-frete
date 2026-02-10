package com.martendal.moto_frete_api.exception.entities;

public class UsuarioNaoPodeSerNullException extends RuntimeException{

    public UsuarioNaoPodeSerNullException(String message) {
        super(message);
    }
}
