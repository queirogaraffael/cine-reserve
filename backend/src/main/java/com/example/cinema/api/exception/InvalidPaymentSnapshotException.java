package com.example.cinema.api.exception;

public class InvalidPaymentSnapshotException extends RuntimeException {
    public InvalidPaymentSnapshotException(String message) {
        super(message);
    }
}
