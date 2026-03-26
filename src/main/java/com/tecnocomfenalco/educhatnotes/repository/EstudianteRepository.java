package com.tecnocomfenalco.educhatnotes.repository;

import com.tecnocomfenalco.educhatnotes.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    Optional<Estudiante> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    List<Estudiante> findByCursoIgnoreCase(String curso);

    List<Estudiante> findByNombresContainingIgnoreCaseOrApellidosContainingIgnoreCase(String nombres, String apellidos);
}