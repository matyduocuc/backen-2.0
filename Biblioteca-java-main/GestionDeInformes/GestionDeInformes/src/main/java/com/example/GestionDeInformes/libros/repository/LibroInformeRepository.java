package com.example.GestionDeInformes.libros.repository;

import com.example.GestionDeInformes.libros.model.LibroView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio de solo lectura para acceder a los datos de libros.
 * NO modifica datos - Solo consultas.
 */
@Repository
public interface LibroInformeRepository extends JpaRepository<LibroView, Long> {
    
    /**
     * Cuenta todos los libros activos.
     */
    long countByActivoTrue();
    
    /**
     * Cuenta libros disponibles (con cantidad disponible > 0).
     */
    @Query("SELECT COUNT(l) FROM LibroView l WHERE l.cantidadDisponible > 0 AND (l.activo = true OR l.activo IS NULL)")
    long countLibrosDisponibles();
    
    /**
     * Cuenta libros no disponibles (cantidad disponible = 0).
     */
    @Query("SELECT COUNT(l) FROM LibroView l WHERE l.cantidadDisponible = 0 AND (l.activo = true OR l.activo IS NULL)")
    long countLibrosNoDisponibles();
    
    /**
     * Obtiene todos los libros activos.
     */
    List<LibroView> findByActivoTrue();
    
    /**
     * Obtiene libros disponibles (cantidad disponible > 0).
     */
    List<LibroView> findByCantidadDisponibleGreaterThanAndActivoTrue(Integer cantidad);
    
    /**
     * Obtiene libros por categoría.
     */
    @Query("SELECT l FROM LibroView l WHERE l.categoriaId = :categoriaId AND (l.activo = true OR l.activo IS NULL)")
    List<LibroView> findByCategoriaId(Long categoriaId);
    
    /**
     * Obtiene libros por autor.
     */
    @Query("SELECT l FROM LibroView l WHERE l.autorId = :autorId AND (l.activo = true OR l.activo IS NULL)")
    List<LibroView> findByAutorId(Long autorId);
}

