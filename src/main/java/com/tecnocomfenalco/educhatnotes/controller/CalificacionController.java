package com.tecnocomfenalco.educhatnotes.controller;

import com.tecnocomfenalco.educhatnotes.model.Calificacion;
import com.tecnocomfenalco.educhatnotes.service.CalificacionService;
import com.tecnocomfenalco.educhatnotes.service.EstudianteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/calificaciones")
public class CalificacionController {

    private final CalificacionService calificacionService;
    private final EstudianteService estudianteService;

    public CalificacionController(CalificacionService calificacionService,
                                  EstudianteService estudianteService) {
        this.calificacionService = calificacionService;
        this.estudianteService = estudianteService;
    }

    @GetMapping("/nueva")
    public String mostrarFormularioNueva(@RequestParam(required = false) Long estudianteId, Model model) {
        Calificacion calificacion = new Calificacion();

        if (estudianteId != null) {
            calificacion.setEstudiante(estudianteService.buscarPorId(estudianteId));
        }

        model.addAttribute("calificacion", calificacion);
        model.addAttribute("estudiantes", estudianteService.listarTodos());

        return "calificaciones/form";
    }

    @PostMapping
    public String guardarCalificacion(@Valid @ModelAttribute("calificacion") Calificacion calificacion,
                                      BindingResult result,
                                      Model model) {

        if (result.hasErrors()) {
            model.addAttribute("estudiantes", estudianteService.listarTodos());
            return "calificaciones/form";
        }

        if (calificacion.getEstudiante() == null || calificacion.getEstudiante().getId() == null) {
            model.addAttribute("estudiantes", estudianteService.listarTodos());
            model.addAttribute("errorMessage", "Debe seleccionar un estudiante");
            return "calificaciones/form";
        }

        calificacionService.guardar(calificacion.getEstudiante().getId(), calificacion);

        return "redirect:/estudiantes/" + calificacion.getEstudiante().getId();
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarCalificacion(@PathVariable Long id) {
        Long estudianteId = calificacionService.buscarPorId(id).getEstudiante().getId();
        calificacionService.eliminar(id);
        return "redirect:/estudiantes/" + estudianteId;
    }
}