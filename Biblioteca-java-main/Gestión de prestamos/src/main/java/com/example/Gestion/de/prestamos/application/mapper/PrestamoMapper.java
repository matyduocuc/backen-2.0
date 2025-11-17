package com.example.Gestion.de.prestamos.application.mapper;

import com.example.Gestion.de.prestamos.application.dto.PrestamoDTO;
import com.example.Gestion.de.prestamos.domain.model.Prestamo;

/**
 * Mapper para convertir entre entidades Prestamo y DTOs PrestamoDTO.
 * Maneja de forma segura la conversión de estados.
 */
public final class PrestamoMapper {
    private PrestamoMapper() {}

    /**
     * Convierte una entidad Prestamo a su DTO correspondiente.
     */
    public static PrestamoDTO toDTO(Prestamo p) {
        if (p == null) return null;
        return PrestamoDTO.builder()
                .id(p.getId())
                .usuarioId(p.getUsuarioId())
                .ejemplarId(p.getEjemplarId())
                .fechaPrestamo(p.getFechaPrestamo())
                .fechaVencimiento(p.getFechaVencimiento())
                .fechaDevolucion(p.getFechaDevolucion())
                .estado(p.getEstado() != null ? p.getEstado().name() : null)
                .renovaciones(p.getRenovaciones())
                .build();
    }

    /**
     * Convierte un DTO PrestamoDTO a su entidad correspondiente.
     * Valida que el estado sea válido antes de convertirlo.
     * 
     * @throws IllegalArgumentException si el estado proporcionado no es válido
     */
    public static Prestamo toEntity(PrestamoDTO dto) {
        if (dto == null) return null;
        
        Prestamo.PrestamoEstado estado = null;
        if (dto.getEstado() != null && !dto.getEstado().isBlank()) {
            try {
                estado = Prestamo.PrestamoEstado.valueOf(dto.getEstado().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                    "Estado inválido: " + dto.getEstado() + 
                    ". Estados válidos: ACTIVO, DEVUELTO, ATRASO, CANCELADO, PERDIDO"
                );
            }
        }
        
        return Prestamo.builder()
                .id(dto.getId())
                .usuarioId(dto.getUsuarioId())
                .ejemplarId(dto.getEjemplarId())
                .fechaPrestamo(dto.getFechaPrestamo())
                .fechaVencimiento(dto.getFechaVencimiento())
                .fechaDevolucion(dto.getFechaDevolucion())
                .estado(estado)
                .renovaciones(dto.getRenovaciones())
                .build();
    }
}
