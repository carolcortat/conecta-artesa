package com.conectaartesa.backend.exception;

// Lançada quando os dados enviados violam uma regra do sistema (vira HTTP 400)
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
