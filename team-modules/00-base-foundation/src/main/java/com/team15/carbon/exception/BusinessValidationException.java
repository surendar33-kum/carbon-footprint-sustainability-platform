package com.team15.carbon.exception;

/**
 * Thrown when business validation rules fail (e.g., duplicate codes or invalid activity types).
 */
public class BusinessValidationException extends RuntimeException {

    public BusinessValidationException(String message) {
        super(message);
    }
}
