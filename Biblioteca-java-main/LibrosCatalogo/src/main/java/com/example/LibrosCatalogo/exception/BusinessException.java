package com.example.LibrosCatalogo.exception;

/**
 * Excepción lanzada cuando se viola una regla de negocio.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}

