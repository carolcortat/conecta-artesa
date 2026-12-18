package com.conectaartesa.backend.exception;

// Lançada quando a operação conflita com o estado atual dos dados (vira HTTP 409)
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
