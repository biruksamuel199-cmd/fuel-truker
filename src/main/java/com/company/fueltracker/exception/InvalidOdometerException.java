package com.company.fueltracker.exception;

public class InvalidOdometerException extends RuntimeException {
    public InvalidOdometerException(String message) {
        super(message);
    }
}
