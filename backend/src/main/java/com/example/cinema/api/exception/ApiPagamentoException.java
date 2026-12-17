package com.example.cinema.api.exception;

public class ApiPagamentoException extends InfrastructureException {
    public ApiPagamentoException(String message, Exception exception) {
        super(message, exception);
    }
}
