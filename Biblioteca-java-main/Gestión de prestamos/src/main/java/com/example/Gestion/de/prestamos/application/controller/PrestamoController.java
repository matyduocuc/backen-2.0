package com.example.Gestion.de.prestamos.application.controller;

import com.example.Gestion.de.prestamos.application.dto.ApiResponse;
import com.example.Gestion.de.prestamos.application.dto.PrestamoDTO;
import com.example.Gestion.de.prestamos.domain.service.PrestamoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller para la gestión de préstamos.
 * Se encarga únicamente de manejar las peticiones HTTP y delegar la lógica de negocio al servicio.
 * El manejo de excepciones se delega al GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/v1/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PrestamoDTO>> crear(@RequestBody @Valid PrestamoDTO dto) {
        PrestamoDTO creado = prestamoService.crearPrestamo(dto);
        return buildSuccessResponse(creado, HttpStatus.CREATED, "Préstamo creado exitosamente");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PrestamoDTO>> obtener(@PathVariable Long id) {
        PrestamoDTO prestamo = prestamoService.obtenerPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Préstamo no encontrado con ID: " + id));
        return buildSuccessResponse(prestamo, HttpStatus.OK, "Préstamo encontrado");
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<ApiResponse<List<PrestamoDTO>>> listarPorUsuario(@PathVariable Long usuarioId) {
        List<PrestamoDTO> prestamos = prestamoService.listarPorUsuario(usuarioId);
        return buildListResponse(prestamos, "Préstamos obtenidos correctamente", 
                "No se encontraron préstamos para el usuario");
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<ApiResponse<List<PrestamoDTO>>> listarPorEstado(@PathVariable String estado) {
        List<PrestamoDTO> prestamos = prestamoService.listarPorEstado(estado);
        return buildListResponse(prestamos, "Préstamos obtenidos correctamente por estado", 
                "No se encontraron préstamos con el estado especificado");
    }

    @PostMapping("/{id}/renovar")
    public ResponseEntity<ApiResponse<PrestamoDTO>> renovar(@PathVariable Long id) {
        PrestamoDTO prestamo = prestamoService.renovar(id);
        return buildSuccessResponse(prestamo, HttpStatus.OK, "Préstamo renovado exitosamente");
    }

    @PostMapping("/{id}/devolver")
    public ResponseEntity<ApiResponse<PrestamoDTO>> devolver(@PathVariable Long id) {
        PrestamoDTO prestamo = prestamoService.devolver(id);
        return buildSuccessResponse(prestamo, HttpStatus.OK, "Préstamo devuelto exitosamente");
    }

    /**
     * Construye una respuesta exitosa con un objeto único.
     */
    private <T> ResponseEntity<ApiResponse<T>> buildSuccessResponse(T data, HttpStatus status, String message) {
        ApiResponse<T> response = new ApiResponse<>(
                true,
                status.value(),
                message,
                data,
                data != null ? 1L : 0L
        );
        return ResponseEntity.status(status).body(response);
    }

    /**
     * Construye una respuesta para listas, manejando el caso de listas vacías.
     */
    private <T> ResponseEntity<ApiResponse<List<T>>> buildListResponse(
            List<T> items, String successMessage, String emptyMessage) {
        if (items == null || items.isEmpty()) {
            ApiResponse<List<T>> response = new ApiResponse<>(
                    false,
                    HttpStatus.NO_CONTENT.value(),
                    emptyMessage,
                    null,
                    0L
            );
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(response);
        }

        ApiResponse<List<T>> response = new ApiResponse<>(
                true,
                HttpStatus.OK.value(),
                successMessage,
                items,
                (long) items.size()
        );
        return ResponseEntity.ok(response);
    }
}
