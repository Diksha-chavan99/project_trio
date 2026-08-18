package com.ledgerpro.ledger_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(TransactionNotFoundException.class)
    public ResponseEntity<Map<String, Object>>
    handleTransactionNotFound(
            TransactionNotFoundException exception) {

        Map<String, Object> error = new HashMap<>();

        error.put(
                "timestamp",
                LocalDateTime.now()
        );

        error.put(
                "status",
                HttpStatus.NOT_FOUND.value()
        );

        error.put(
                "error",
                "Transaction Not Found"
        );

        error.put(
                "message",
                exception.getMessage()
        );

        return new ResponseEntity<>(
                error,
                HttpStatus.NOT_FOUND
        );
    }
}