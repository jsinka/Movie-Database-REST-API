package com.kmdb.movie_api.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.nio.file.AccessDeniedException;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    // Catches @Valid failures in POST/PATCH request bodies
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleMethodArgumentNotValid(MethodArgumentNotValidException notValidEx) {

        Map<String, String> errors = new HashMap<>();
        notValidEx.getBindingResult().getFieldErrors().forEach(error -> {
            errors.put(error.getField(), error.getDefaultMessage());
        });

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, String>> handleConstraintViolation(ConstraintViolationException constraintViolationEx) {

        Map<String, String> errors = new HashMap<>();
        constraintViolationEx.getConstraintViolations().forEach(violation -> {
            String fieldName = violation.getPropertyPath().toString();
            errors.put(fieldName.substring(fieldName.lastIndexOf('.') + 1), violation.getMessage());
        });

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleHttpMessageNotReadable(HttpMessageNotReadableException notReadableHttpEx) {
        Map<String, String> errors = new HashMap<>();

        // Check, if the cause is specifically a bad format, like an invalid date
        if (notReadableHttpEx.getCause() instanceof InvalidFormatException) {
            InvalidFormatException ife = (InvalidFormatException) notReadableHttpEx.getCause();
            // Extract the field name that caused the error
            String fieldName = ife.getPath().get(0).getFieldName();
            errors.put(fieldName, "Invalid format. Expected format is yyyy-MM-dd");
        } else {
            errors.put("error", "Malformed JSON request body");
        }

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> handleResourceNotFound(ResourceNotFoundException resourceEx) {
        // Returns the message from service, for example "Movie not found with id: 5" and sets the status to 404.
        return new ResponseEntity<>(resourceEx.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException illegalArgEx) {
        // Returns the message from service (e.g., "Genre ID must be a positive number.")
        // and sets the status to 400.
        return new ResponseEntity<>(illegalArgEx.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleIllegalStateException(IllegalStateException illegalStateEx) {
        return new ResponseEntity<>(illegalStateEx.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(PaginationException.class)
    public ResponseEntity<Map<String, String>> handlePaginationException(PaginationException paginationEx) {
        Map<String, String> errorBody = new HashMap<>();
        errorBody.put("Error", paginationEx.getMessage());

        return new ResponseEntity<>(errorBody, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleAccessDenied(AccessDeniedException accessDeniedEx) {
        Map<String, String> error = new HashMap<>();
        error.put("Error", "You do not have permission to perform this action (ADMIN privileges required!");
        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }
}