package com.tecnocomfenalco.educhatnotes.repository;

import com.tecnocomfenalco.educhatnotes.model.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {

    List<Calificacion> findByEstudianteId(Long estudianteId);

    @Query("""
        select avg(c.nota)
        from Calificacion c
        where c.estudiante.id = :estudianteId
    """)
    BigDecimal obtenerPromedioPorEstudiante(Long estudianteId);

    @Query("""
        select count(c)
        from Calificacion c
    """)
    Long contarCalificaciones();
}