package com.example.cinema.api.exception;

public class ExternalServicePermanentException extends RuntimeException {
    public ExternalServicePermanentException(String message) {
        super(message);
    }
}
