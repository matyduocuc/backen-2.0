package com.example.GestionDeInformes.application.dto;

/**
 * DTO para resumen de información de libros en los informes.
 */
public class LibrosResumenDTO {
    private long totalLibros;
    private long librosActivos;
    private long librosDisponibles;
    private long librosNoDisponibles;
    private long totalEjemplares;
    private long ejemplaresDisponibles;
    private long ejemplaresPrestados;

    public long getTotalLibros() { return totalLibros; }
    public void setTotalLibros(long totalLibros) { this.totalLibros = totalLibros; }

    public long getLibrosActivos() { return librosActivos; }
    public void setLibrosActivos(long librosActivos) { this.librosActivos = librosActivos; }

    public long getLibrosDisponibles() { return librosDisponibles; }
    public void setLibrosDisponibles(long librosDisponibles) { this.librosDisponibles = librosDisponibles; }

    public long getLibrosNoDisponibles() { return librosNoDisponibles; }
    public void setLibrosNoDisponibles(long librosNoDisponibles) { this.librosNoDisponibles = librosNoDisponibles; }

    public long getTotalEjemplares() { return totalEjemplares; }
    public void setTotalEjemplares(long totalEjemplares) { this.totalEjemplares = totalEjemplares; }

    public long getEjemplaresDisponibles() { return ejemplaresDisponibles; }
    public void setEjemplaresDisponibles(long ejemplaresDisponibles) { this.ejemplaresDisponibles = ejemplaresDisponibles; }

    public long getEjemplaresPrestados() { return ejemplaresPrestados; }
    public void setEjemplaresPrestados(long ejemplaresPrestados) { this.ejemplaresPrestados = ejemplaresPrestados; }
}

