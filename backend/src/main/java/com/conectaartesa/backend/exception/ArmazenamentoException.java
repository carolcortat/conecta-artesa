package com.conectaartesa.backend.exception;

// Lançada quando não é possível gravar um arquivo no disco (vira HTTP 500)
public class ArmazenamentoException extends RuntimeException {

    public ArmazenamentoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
