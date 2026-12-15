package com.example.core_ledger.config.exceptions;



public class BadRequestException extends RuntimeException{
    public BadRequestException(String message) {
        super(message);
    }
}
