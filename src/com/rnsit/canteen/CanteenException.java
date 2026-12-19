package com.rnsit.canteen;

/**
 * Custom exception class to demonstrate Exception Handling in Core Java.
 * Used for invalid user inputs, cart errors, authentication, and file I/O issues.
 */
public class CanteenException extends Exception {

    private static final long serialVersionUID = 1L;

    public CanteenException(String message) {
        super(message);
    }

    public CanteenException(String message, Throwable cause) {
        super(message, cause);
    }
}
