package com.example.LibrosCatalogo.exception;

/**
 * Excepción lanzada cuando se intenta crear un recurso que ya existe (ej: ISBN duplicado).
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}

