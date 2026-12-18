package com.example.core_ledger.common.exceptions;



public class BadRequestException extends RuntimeException{
    public BadRequestException(String message) {
        super(message);
    }
}
