package com.example.cinema.api.exception;

public class ExternalServiceTemporaryException extends RuntimeException {
    public ExternalServiceTemporaryException(String message) {
        super(message);
    }
}
