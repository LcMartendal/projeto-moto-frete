package com.martendal.moto_frete_api.exception.entities;

public class LoginNaoEncontradoException extends RuntimeException{

    public LoginNaoEncontradoException(String message) {
        super(message);
    }
}
