package com.ebill.exception;

/**
 * Custom exception thrown when no customer is found
 * for the given email domain search.
 * US005 - Exception requirement.
 */
public class CustomerNotFoundException extends Exception {

    public CustomerNotFoundException(String emailDomain) {
        super("No such customer is registered with " + emailDomain);
    }
}
