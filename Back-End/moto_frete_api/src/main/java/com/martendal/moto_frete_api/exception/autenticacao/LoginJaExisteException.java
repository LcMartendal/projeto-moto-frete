package com.martendal.moto_frete_api.exception.autenticacao;

public class LoginJaExisteException extends RuntimeException{

    public LoginJaExisteException() { super("Login já existe"); }

}
