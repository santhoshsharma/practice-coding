package com.example.cart.api;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.example.cart.service.InvalidQuantityException;
import com.example.cart.service.UnknownProductException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(InvalidQuantityException.class)
    public ResponseEntity<Map<String, String>> invalidQuantity(InvalidQuantityException exception) {
        return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(UnknownProductException.class)
    public ResponseEntity<Map<String, String>> unknownProduct(UnknownProductException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", exception.getMessage()));
    }
}
