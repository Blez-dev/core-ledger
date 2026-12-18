package com.example.core_ledger.common.exceptions;


import com.example.core_ledger.common.exceptions.models.CustomResourceNotFoundException;
import com.example.core_ledger.common.exceptions.models.ErrorResponseModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponseModel> badRequestExceptionMethod(BadRequestException badRequestException){
        ErrorResponseModel errorResponseModel= new ErrorResponseModel();
        errorResponseModel.setStatus(HttpStatus.BAD_REQUEST.value());
        errorResponseModel.setMessage(badRequestException.getMessage());
        return  ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponseModel);
    }


    @ExceptionHandler(CustomResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseModel> ResourceNotFoundException(CustomResourceNotFoundException customResourceNotFoundException){
        ErrorResponseModel errorResponseModel= new ErrorResponseModel();
        errorResponseModel.setStatus(HttpStatus.NOT_FOUND.value());
        errorResponseModel.setMessage(customResourceNotFoundException.getMessage());
        return  ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponseModel);
    }


}
