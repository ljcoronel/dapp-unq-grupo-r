package com.dappunq.controller.handlers;

import com.dappunq.model.valuation.ValuationDomainException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class ValuationExceptionHandler {
    private static final String message = "message";

    @ExceptionHandler(ValuationDomainException.class)
    public ResponseEntity<Map<String, String>> invalid(ValuationDomainException e) {
        if (e.getMessage() != null && e.getMessage().contains("No existe tipo actual")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(message, e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of(message, e.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> missing(NoSuchElementException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(message, e.getMessage()));
    }
}
