package com.example.LibrosCatalogo.service;

import com.example.LibrosCatalogo.dto.*;
import com.example.LibrosCatalogo.exception.*;
import com.example.LibrosCatalogo.model.*;
import com.example.LibrosCatalogo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de gestión de libros.
 * Contiene toda la lógica de negocio relacionada con libros.
 */
@Service
public class LibroServiceImpl implements LibroService {

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;
    private final CategoriaRepository categoriaRepository;

    @Autowired
    public LibroServiceImpl(LibroRepository libroRepository, 
                          AutorRepository autorRepository, 
                          CategoriaRepository categoriaRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    @Transactional
    public LibroDTO crearLibro(LibroCreateRequest request) {
        // Validar ISBN único
        if (libroRepository.existsByIsbn(request.getIsbn())) {
            throw new DuplicateResourceException("Ya existe un libro con el ISBN: " + request.getIsbn());
        }

        // Validar y obtener autor
        Autor autor = autorRepository.findById(request.getAutorId())
                .orElseThrow(() -> new ResourceNotFoundException("Autor no encontrado con ID: " + request.getAutorId()));

        // Validar y obtener categoría
        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + request.getCategoriaId()));

        // Validar cantidad total
        if (request.getCantidadTotal() == null || request.getCantidadTotal() < 0) {
            throw new BusinessException("La cantidad total debe ser mayor o igual a 0");
        }

        // Crear libro
        Libro libro = new Libro(
            request.getTitulo(),
            request.getIsbn(),
            request.getDescripcion(),
            request.getAnioPublicacion(),
            request.getEditorial(),
            request.getIdioma(),
            request.getPaginas(),
            request.getCantidadTotal(),
            autor,
            categoria
        );

        libro.setPortadaUrl(request.getPortadaUrl());

        Libro libroGuardado = libroRepository.save(libro);
        return convertirADTO(libroGuardado);
    }

    @Override
    @Transactional
    public LibroDTO actualizarLibro(Long id, LibroCreateRequest request) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con ID: " + id));

        // Verificar ISBN único si cambió
        if (!libro.getIsbn().equals(request.getIsbn()) && 
            libroRepository.existsByIsbn(request.getIsbn())) {
            throw new DuplicateResourceException("Ya existe un libro con el ISBN: " + request.getIsbn());
        }

        // Validar cantidad total
        if (request.getCantidadTotal() != null && request.getCantidadTotal() < 0) {
            throw new BusinessException("La cantidad total debe ser mayor o igual a 0");
        }

        // Actualizar campos básicos
        libro.setTitulo(request.getTitulo());
        libro.setIsbn(request.getIsbn());
        libro.setDescripcion(request.getDescripcion());
        libro.setAnioPublicacion(request.getAnioPublicacion());
        libro.setEditorial(request.getEditorial());
        libro.setIdioma(request.getIdioma());
        libro.setPaginas(request.getPaginas());
        libro.setPortadaUrl(request.getPortadaUrl());

        // Actualizar cantidad total si se proporciona
        if (request.getCantidadTotal() != null) {
            int diferencia = request.getCantidadTotal() - libro.getCantidadTotal();
            libro.setCantidadTotal(request.getCantidadTotal());
            // Ajustar cantidad disponible manteniendo la diferencia
            int nuevaCantidadDisponible = Math.max(0, libro.getCantidadDisponible() + diferencia);
            libro.setCantidadDisponible(nuevaCantidadDisponible);
        }

        // Actualizar autor si cambió
        if (!libro.getAutor().getId().equals(request.getAutorId())) {
            Autor nuevoAutor = autorRepository.findById(request.getAutorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Autor no encontrado con ID: " + request.getAutorId()));
            libro.setAutor(nuevoAutor);
        }

        // Actualizar categoría si cambió
        if (!libro.getCategoria().getId().equals(request.getCategoriaId())) {
            Categoria nuevaCategoria = categoriaRepository.findById(request.getCategoriaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + request.getCategoriaId()));
            libro.setCategoria(nuevaCategoria);
        }

        Libro libroActualizado = libroRepository.save(libro);
        return convertirADTO(libroActualizado);
    }

    @Override
    @Transactional
    public void eliminarLibro(Long id) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con ID: " + id));
        libro.setActivo(false);
        libroRepository.save(libro);
    }

    @Override
    public LibroDTO obtenerLibroPorId(Long id) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con ID: " + id));
        return convertirADTO(libro);
    }

    @Override
    public List<LibroDTO> obtenerTodosLosLibros() {
        List<Libro> librosActivos = libroRepository.findByActivoTrue();
        return librosActivos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<LibroDTO> buscarLibros(BusquedaRequest request) {
        List<Libro> libros;
        
        if (request.getTermino() != null && !request.getTermino().trim().isEmpty()) {
            libros = libroRepository.buscarPorTermino(request.getTermino().trim());
        } else if (request.getCategoria() != null && !request.getCategoria().trim().isEmpty()) {
            libros = libroRepository.findByCategoriaNombre(request.getCategoria().trim());
        } else if (request.getAutor() != null && !request.getAutor().trim().isEmpty()) {
            libros = libroRepository.findByAutorNombreContainingIgnoreCase(request.getAutor().trim());
        } else {
            libros = libroRepository.findByActivoTrue();
        }

        // Filtrar por disponibilidad si se solicita
        if (Boolean.TRUE.equals(request.getSoloDisponibles())) {
            libros = libros.stream()
                    .filter(libro -> libro.getCantidadDisponible() > 0)
                    .collect(Collectors.toList());
        }

        return libros.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<LibroDTO> obtenerLibrosDisponibles() {
        List<Libro> librosDisponibles = libroRepository.findByCantidadDisponibleGreaterThan(0);
        return librosDisponibles.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<LibroDTO> obtenerLibrosPorCategoria(String categoria) {
        List<Libro> librosPorCategoria = libroRepository.findByCategoriaNombre(categoria);
        return librosPorCategoria.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<LibroDTO> obtenerLibrosPorAutor(String autor) {
        List<Libro> librosPorAutor = libroRepository.findByAutorNombreContainingIgnoreCase(autor);
        return librosPorAutor.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public LibroDTO actualizarStock(Long id, Integer nuevaCantidad) {
        if (nuevaCantidad == null || nuevaCantidad < 0) {
            throw new BusinessException("La cantidad debe ser mayor o igual a 0");
        }

        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con ID: " + id));
        
        // Guardar la cantidad actual antes de cambiarla
        int cantidadActual = libro.getCantidadTotal();
        libro.setCantidadTotal(nuevaCantidad);
        
        // Calcular diferencia y ajustar cantidad disponible
        int diferencia = nuevaCantidad - cantidadActual;
        int nuevaCantidadDisponible = Math.max(0, libro.getCantidadDisponible() + diferencia);
        libro.setCantidadDisponible(nuevaCantidadDisponible);
        
        Libro libroActualizado = libroRepository.save(libro);
        return convertirADTO(libroActualizado);
    }

    @Override
    public boolean existeLibroPorIsbn(String isbn) {
        return libroRepository.existsByIsbn(isbn);
    }

    /**
     * Convierte una entidad Libro a su DTO correspondiente.
     * 
     * @param libro La entidad Libro a convertir
     * @return El DTO con los datos del libro
     */
    private LibroDTO convertirADTO(Libro libro) {
        if (libro == null) {
            return null;
        }

        LibroDTO dto = new LibroDTO();
        dto.setId(libro.getId());
        dto.setTitulo(libro.getTitulo());
        dto.setIsbn(libro.getIsbn());
        dto.setDescripcion(libro.getDescripcion());
        dto.setAnioPublicacion(libro.getAnioPublicacion());
        dto.setEditorial(libro.getEditorial());
        dto.setIdioma(libro.getIdioma());
        dto.setPaginas(libro.getPaginas());
        dto.setPortadaUrl(libro.getPortadaUrl());
        dto.setCantidadTotal(libro.getCantidadTotal());
        dto.setCantidadDisponible(libro.getCantidadDisponible());
        dto.setActivo(libro.getActivo());
        dto.setFechaCreacion(libro.getFechaCreacion());

        // Convertir autor
        if (libro.getAutor() != null) {
            LibroDTO.AutorDTO autorDTO = new LibroDTO.AutorDTO();
            autorDTO.setId(libro.getAutor().getId());
            autorDTO.setNombre(libro.getAutor().getNombre());
            autorDTO.setApellido(libro.getAutor().getApellido());
            autorDTO.setNacionalidad(libro.getAutor().getNacionalidad());
            dto.setAutor(autorDTO);
        }

        // Convertir categoría
        if (libro.getCategoria() != null) {
            LibroDTO.CategoriaDTO categoriaDTO = new LibroDTO.CategoriaDTO();
            categoriaDTO.setId(libro.getCategoria().getId());
            categoriaDTO.setNombre(libro.getCategoria().getNombre());
            categoriaDTO.setDescripcion(libro.getCategoria().getDescripcion());
            dto.setCategoria(categoriaDTO);
        }

        return dto;
    }
}