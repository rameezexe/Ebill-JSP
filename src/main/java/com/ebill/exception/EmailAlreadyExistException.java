package com.ebill.exception;

/**
 * Custom exception thrown when a customer attempts to register
 * with an email address that already exists in the system.
 * US001 - Custom Exception requirement.
 */
public class EmailAlreadyExistException extends Exception {

    public EmailAlreadyExistException() {
        super("Customer with the mentioned Email already registered.");
    }

    public EmailAlreadyExistException(String message) {
        super(message);
    }
}
