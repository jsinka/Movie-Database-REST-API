package com.kmdb.movie_api.exception;

import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    // Constructor that accepts a message (e.g., "Movie not found with id: 5")
    public ResourceNotFoundException(String message) {
        super(message);
    }
}