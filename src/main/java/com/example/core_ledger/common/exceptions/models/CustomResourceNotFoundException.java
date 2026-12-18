package com.example.core_ledger.common.exceptions.models;



public class CustomResourceNotFoundException extends RuntimeException {
    public CustomResourceNotFoundException(String message){
        super(message);
    }
}
