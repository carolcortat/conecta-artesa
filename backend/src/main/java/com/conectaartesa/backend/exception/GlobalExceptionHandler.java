package com.conectaartesa.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Traduz as exceções dos services para respostas HTTP, num único lugar.
// Assim os controllers não precisam montar ResponseEntity de erro em cada endpoint.
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<String> tratarRegraNegocio(RegraNegocioException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<String> tratarConflito(ConflitoException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Void> tratarNaoEncontrado(RecursoNaoEncontradoException e) {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(ArmazenamentoException.class)
    public ResponseEntity<String> tratarArmazenamento(ArmazenamentoException e) {
        return ResponseEntity.internalServerError().body(e.getMessage());
    }
}
