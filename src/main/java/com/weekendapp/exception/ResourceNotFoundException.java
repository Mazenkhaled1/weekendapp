package com.weekendapp.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(Long id) {
        super("Weekend plan with id " + id + " not found");
    }
}
