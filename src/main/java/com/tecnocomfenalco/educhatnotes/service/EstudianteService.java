package com.tecnocomfenalco.educhatnotes.service;

import com.tecnocomfenalco.educhatnotes.exception.ResourceNotFoundException;
import com.tecnocomfenalco.educhatnotes.model.Estudiante;
import com.tecnocomfenalco.educhatnotes.repository.EstudianteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    public EstudianteService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    public List<Estudiante> listarTodos() {
        return estudianteRepository.findAll();
    }

    public Estudiante buscarPorId(Long id) {
        return estudianteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el estudiante con id: " + id));
    }

    public Estudiante guardar(Estudiante estudiante) {
        validarCorreoUnicoParaNuevo(estudiante.getCorreo());
        return estudianteRepository.save(estudiante);
    }

    public Estudiante actualizar(Long id, Estudiante datosActualizados) {
        Estudiante estudianteExistente = buscarPorId(id);

        validarCorreoUnicoEnActualizacion(id, datosActualizados.getCorreo());

        estudianteExistente.setNombres(datosActualizados.getNombres());
        estudianteExistente.setApellidos(datosActualizados.getApellidos());
        estudianteExistente.setCorreo(datosActualizados.getCorreo());
        estudianteExistente.setCurso(datosActualizados.getCurso());

        return estudianteRepository.save(estudianteExistente);
    }

    public void eliminar(Long id) {
        Estudiante estudiante = buscarPorId(id);
        estudianteRepository.delete(estudiante);
    }

    public long contarEstudiantes() {
        return estudianteRepository.count();
    }

    private void validarCorreoUnicoParaNuevo(String correo) {
        if (estudianteRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("Ya existe un estudiante registrado con el correo: " + correo);
        }
    }

    private void validarCorreoUnicoEnActualizacion(Long id, String correo) {
        estudianteRepository.findByCorreo(correo).ifPresent(estudiante -> {
            if (!estudiante.getId().equals(id)) {
                throw new IllegalArgumentException("Ya existe otro estudiante registrado con el correo: " + correo);
            }
        });
    }

    public List<Estudiante> buscarPorTexto(String texto) {
        return estudianteRepository.findByNombresContainingIgnoreCaseOrApellidosContainingIgnoreCase(texto, texto);
    }
}
