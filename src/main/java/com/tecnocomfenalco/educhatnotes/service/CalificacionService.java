package com.tecnocomfenalco.educhatnotes.service;

import com.tecnocomfenalco.educhatnotes.exception.ResourceNotFoundException;
import com.tecnocomfenalco.educhatnotes.model.Calificacion;
import com.tecnocomfenalco.educhatnotes.model.Estudiante;
import com.tecnocomfenalco.educhatnotes.repository.CalificacionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CalificacionService {

    private final CalificacionRepository calificacionRepository;
    private final EstudianteService estudianteService;

    public CalificacionService(CalificacionRepository calificacionRepository,
                               EstudianteService estudianteService) {
        this.calificacionRepository = calificacionRepository;
        this.estudianteService = estudianteService;
    }

    public List<Calificacion> listarTodas() {
        return calificacionRepository.findAll();
    }

    public List<Calificacion> listarPorEstudiante(Long estudianteId) {
        estudianteService.buscarPorId(estudianteId);
        return calificacionRepository.findByEstudianteId(estudianteId);
    }

    public Calificacion buscarPorId(Long id) {
        return calificacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la calificación con id: " + id));
    }

    public Calificacion guardar(Long estudianteId, Calificacion calificacion) {
        Estudiante estudiante = estudianteService.buscarPorId(estudianteId);
        validarNota(calificacion.getNota());
        calificacion.setEstudiante(estudiante);
        return calificacionRepository.save(calificacion);
    }

    public BigDecimal obtenerPromedioPorEstudiante(Long estudianteId) {
        estudianteService.buscarPorId(estudianteId);
        BigDecimal promedio = calificacionRepository.obtenerPromedioPorEstudiante(estudianteId);
        return promedio != null ? promedio : BigDecimal.ZERO;
    }

    public long contarCalificaciones() {
        Long total = calificacionRepository.contarCalificaciones();
        return total != null ? total : 0L;
    }

    public void eliminar(Long id) {
        Calificacion calificacion = buscarPorId(id);
        calificacionRepository.delete(calificacion);
    }

    private void validarNota(BigDecimal nota) {
        if (nota == null) {
            throw new IllegalArgumentException("La nota no puede ser nula");
        }
        if (nota.compareTo(BigDecimal.ZERO) < 0 || nota.compareTo(new BigDecimal("5.0")) > 0) {
            throw new IllegalArgumentException("La nota debe estar entre 0.0 y 5.0");
        }
    }
}