package com.example.Gestion.de.prestamos.domain.service;

import com.example.Gestion.de.prestamos.application.dto.PrestamoDTO;
import com.example.Gestion.de.prestamos.application.mapper.PrestamoMapper;
import com.example.Gestion.de.prestamos.config.PrestamosProperties;
import com.example.Gestion.de.prestamos.domain.model.Multa;
import com.example.Gestion.de.prestamos.domain.model.Prestamo;
import com.example.Gestion.de.prestamos.domain.repository.MultaRepository;
import com.example.Gestion.de.prestamos.domain.repository.PrestamoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Servicio para la gestión de préstamos.
 * Contiene toda la lógica de negocio relacionada con préstamos.
 */
@Service
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final MultaRepository multaRepository;
    private final PrestamosProperties properties;

    public PrestamoService(PrestamoRepository prestamoRepository,
                           MultaRepository multaRepository,
                           PrestamosProperties properties) {
        this.prestamoRepository = prestamoRepository;
        this.multaRepository = multaRepository;
        this.properties = properties;
    }

    @Transactional
    public PrestamoDTO crearPrestamo(PrestamoDTO dto) {
        // Validar que el ejemplar no esté ya prestado (ACTIVO o ATRASO)
        boolean enUso = prestamoRepository.existsByEjemplarIdAndEstadoIn(
                dto.getEjemplarId(),
                List.of(Prestamo.PrestamoEstado.ACTIVO, Prestamo.PrestamoEstado.ATRASO)
        );
        if (enUso) {
            throw new IllegalStateException("El ejemplar con ID " + dto.getEjemplarId() + " ya está prestado");
        }

        // Validar que el usuarioId y ejemplarId no sean nulos
        if (dto.getUsuarioId() == null) {
            throw new IllegalArgumentException("El ID de usuario es obligatorio");
        }
        if (dto.getEjemplarId() == null) {
            throw new IllegalArgumentException("El ID de ejemplar es obligatorio");
        }

        Prestamo entidad = PrestamoMapper.toEntity(dto);
        
        // Establecer valores por defecto si no se proporcionan
        if (entidad.getFechaPrestamo() == null) {
            entidad.setFechaPrestamo(LocalDate.now());
        }
        if (entidad.getFechaVencimiento() == null) {
            entidad.setFechaVencimiento(entidad.getFechaPrestamo().plusDays(properties.getDiasPorDefecto()));
        }
        if (entidad.getEstado() == null) {
            entidad.setEstado(Prestamo.PrestamoEstado.ACTIVO);
        }
        if (entidad.getRenovaciones() == null) {
            entidad.setRenovaciones(0);
        }

        // Validar que la fecha de vencimiento sea posterior a la fecha de préstamo
        if (entidad.getFechaVencimiento().isBefore(entidad.getFechaPrestamo())) {
            throw new IllegalArgumentException("La fecha de vencimiento debe ser posterior a la fecha de préstamo");
        }

        Prestamo guardado = prestamoRepository.save(entidad);
        return PrestamoMapper.toDTO(guardado);
    }

    public Optional<PrestamoDTO> obtenerPorId(Long id) {
        return prestamoRepository.findById(id).map(PrestamoMapper::toDTO);
    }

    public List<PrestamoDTO> listarPorUsuario(Long usuarioId) {
        return prestamoRepository.findByUsuarioId(usuarioId)
                .stream().map(PrestamoMapper::toDTO).toList();
    }

    public List<PrestamoDTO> listarPorEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("El estado no puede estar vacío");
        }
        
        Prestamo.PrestamoEstado estadoEnum;
        try {
            estadoEnum = Prestamo.PrestamoEstado.valueOf(estado.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Estado inválido: " + estado + 
                ". Estados válidos: ACTIVO, DEVUELTO, ATRASO, CANCELADO, PERDIDO"
            );
        }
        
        return prestamoRepository.findByEstado(estadoEnum)
                .stream()
                .map(PrestamoMapper::toDTO)
                .toList();
    }

    @Transactional
    public PrestamoDTO renovar(Long idPrestamo) {
        Prestamo prestamo = prestamoRepository.findById(idPrestamo)
                .orElseThrow(() -> new IllegalArgumentException("Préstamo no encontrado con ID: " + idPrestamo));
        
        // Validar que el préstamo esté en un estado renovable
        if (prestamo.getEstado() != Prestamo.PrestamoEstado.ACTIVO && 
            prestamo.getEstado() != Prestamo.PrestamoEstado.ATRASO) {
            throw new IllegalStateException(
                "Solo se puede renovar un préstamo ACTIVO o en ATRASO. Estado actual: " + prestamo.getEstado()
            );
        }
        
        // Validar límite de renovaciones
        if (prestamo.getRenovaciones() >= properties.getMaxRenovaciones()) {
            throw new IllegalStateException(
                "Se alcanzó el máximo de renovaciones permitidas: " + properties.getMaxRenovaciones()
            );
        }
        
        // Realizar la renovación
        prestamo.setRenovaciones(prestamo.getRenovaciones() + 1);
        prestamo.setFechaVencimiento(prestamo.getFechaVencimiento().plusDays(properties.getDiasPorDefecto()));
        
        // Si estaba en ATRASO pero se renueva, se vuelve ACTIVO
        if (prestamo.getEstado() == Prestamo.PrestamoEstado.ATRASO) {
            prestamo.setEstado(Prestamo.PrestamoEstado.ACTIVO);
        }
        
        return PrestamoMapper.toDTO(prestamoRepository.save(prestamo));
    }

    @Transactional
    public PrestamoDTO devolver(Long idPrestamo) {
        Prestamo prestamo = prestamoRepository.findById(idPrestamo)
                .orElseThrow(() -> new IllegalArgumentException("Préstamo no encontrado con ID: " + idPrestamo));
        
        // Si ya está devuelto, retornar sin cambios (operación idempotente)
        if (prestamo.getEstado() == Prestamo.PrestamoEstado.DEVUELTO) {
            return PrestamoMapper.toDTO(prestamo);
        }
        
        // Validar que el préstamo no esté cancelado o perdido
        if (prestamo.getEstado() == Prestamo.PrestamoEstado.CANCELADO) {
            throw new IllegalStateException("No se puede devolver un préstamo cancelado");
        }
        if (prestamo.getEstado() == Prestamo.PrestamoEstado.PERDIDO) {
            throw new IllegalStateException("No se puede devolver un préstamo marcado como perdido");
        }
        
        // Registrar la devolución
        prestamo.setFechaDevolucion(LocalDate.now());
        prestamo.setEstado(Prestamo.PrestamoEstado.DEVUELTO);
        
        return PrestamoMapper.toDTO(prestamoRepository.save(prestamo));
    }

    /**
     * Evalúa los préstamos vencidos y genera multas automáticamente.
     * Este método debe ser llamado periódicamente por un scheduler.
     */
    @Transactional
    public void evaluarAtrasosYGenerarMultas() {
        LocalDate hoy = LocalDate.now();
        List<Prestamo> vencidos = prestamoRepository.findByEstadoNotAndFechaVencimientoBefore(
                Prestamo.PrestamoEstado.DEVUELTO, hoy);
        
        for (Prestamo prestamo : vencidos) {
            // Calcular días de mora
            long diasMora = ChronoUnit.DAYS.between(prestamo.getFechaVencimiento(), hoy);
            if (diasMora <= 0) continue;
            
            // Actualizar estado a ATRASO si no lo está ya
            if (prestamo.getEstado() != Prestamo.PrestamoEstado.ATRASO) {
                prestamo.setEstado(Prestamo.PrestamoEstado.ATRASO);
            }
            
            // Verificar si ya existe una multa pendiente para este préstamo
            boolean existeMultaPendiente = multaRepository.existsByPrestamoIdAndEstado(
                    prestamo.getId(), Multa.MultaEstado.PENDIENTE);
            
            // Crear multa solo si no existe una pendiente
            if (!existeMultaPendiente) {
                BigDecimal monto = properties.getTarifaDiaria().multiply(BigDecimal.valueOf(diasMora));
                
                Multa multa = Multa.builder()
                        .prestamo(prestamo)
                        .diasMora((int) diasMora)
                        .monto(monto)
                        .estado(Multa.MultaEstado.PENDIENTE)
                        .motivo("Devolución atrasada - " + diasMora + " día(s) de mora")
                        .build();
                multaRepository.save(multa);
            }
            
            prestamoRepository.save(prestamo);
        }
    }
}
