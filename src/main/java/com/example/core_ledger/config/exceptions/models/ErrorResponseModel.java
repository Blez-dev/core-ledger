package com.example.core_ledger.config.exceptions.models;


import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ErrorResponseModel {
    private int status;
    private String message;

}
