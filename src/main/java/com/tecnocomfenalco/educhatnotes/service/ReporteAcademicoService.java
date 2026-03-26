package com.tecnocomfenalco.educhatnotes.service;

import com.tecnocomfenalco.educhatnotes.model.Estudiante;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ReporteAcademicoService {

    private static final BigDecimal UMBRAL_RIESGO = new BigDecimal("3.0");

    private final EstudianteService estudianteService;
    private final CalificacionService calificacionService;

    public ReporteAcademicoService(EstudianteService estudianteService,
                                   CalificacionService calificacionService) {
        this.estudianteService = estudianteService;
        this.calificacionService = calificacionService;
    }

    public BigDecimal calcularPromedioEstudiante(Long estudianteId) {
        return calificacionService.obtenerPromedioPorEstudiante(estudianteId)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public List<EstudianteResumen> obtenerResumenEstudiantes() {
        List<Estudiante> estudiantes = estudianteService.listarTodos();
        List<EstudianteResumen> resumenes = new ArrayList<>();

        for (Estudiante estudiante : estudiantes) {
            BigDecimal promedio = calificacionService.obtenerPromedioPorEstudiante(estudiante.getId());
            promedio = promedio.setScale(2, RoundingMode.HALF_UP);

            resumenes.add(new EstudianteResumen(
                    estudiante.getId(),
                    estudiante.getNombreCompleto(),
                    estudiante.getCurso(),
                    promedio
            ));
        }

        return resumenes;
    }

    public List<EstudianteResumen> obtenerEstudiantesEnRiesgo() {
        return obtenerResumenEstudiantes().stream()
                .filter(e -> e.getPromedio().compareTo(UMBRAL_RIESGO) < 0)
                .sorted(Comparator.comparing(EstudianteResumen::getPromedio))
                .toList();
    }

    public EstudianteResumen obtenerMejorPromedio() {
        return obtenerResumenEstudiantes().stream()
                .max(Comparator.comparing(EstudianteResumen::getPromedio))
                .orElse(null);
    }

    public String generarResumenGeneral() {
        long totalEstudiantes = estudianteService.contarEstudiantes();
        long totalCalificaciones = calificacionService.contarCalificaciones();
        int estudiantesEnRiesgo = obtenerEstudiantesEnRiesgo().size();
        EstudianteResumen mejor = obtenerMejorPromedio();

        String mejorTexto = mejor != null
                ? mejor.getNombreCompleto() + " con promedio " + mejor.getPromedio()
                : "No disponible";

        return """
                Resumen académico general:
                - Total de estudiantes: %d
                - Total de calificaciones: %d
                - Estudiantes en riesgo: %d
                - Mejor promedio: %s
                """.formatted(totalEstudiantes, totalCalificaciones, estudiantesEnRiesgo, mejorTexto);
    }

    public static class EstudianteResumen {
        private Long estudianteId;
        private String nombreCompleto;
        private String curso;
        private BigDecimal promedio;

        public EstudianteResumen() {
        }

        public EstudianteResumen(Long estudianteId, String nombreCompleto, String curso, BigDecimal promedio) {
            this.estudianteId = estudianteId;
            this.nombreCompleto = nombreCompleto;
            this.curso = curso;
            this.promedio = promedio;
        }

        public Long getEstudianteId() {
            return estudianteId;
        }

        public void setEstudianteId(Long estudianteId) {
            this.estudianteId = estudianteId;
        }

        public String getNombreCompleto() {
            return nombreCompleto;
        }

        public void setNombreCompleto(String nombreCompleto) {
            this.nombreCompleto = nombreCompleto;
        }

        public String getCurso() {
            return curso;
        }

        public void setCurso(String curso) {
            this.curso = curso;
        }

        public BigDecimal getPromedio() {
            return promedio;
        }

        public void setPromedio(BigDecimal promedio) {
            this.promedio = promedio;
        }
    }
}