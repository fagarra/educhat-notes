package com.tecnocomfenalco.educhatnotes.controller;

import com.tecnocomfenalco.educhatnotes.model.Estudiante;
import com.tecnocomfenalco.educhatnotes.service.CalificacionService;
import com.tecnocomfenalco.educhatnotes.service.EstudianteService;
import com.tecnocomfenalco.educhatnotes.service.ReporteAcademicoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/estudiantes")
public class EstudianteController {

    private final EstudianteService estudianteService;
    private final CalificacionService calificacionService;
    private final ReporteAcademicoService reporteAcademicoService;

    public EstudianteController(EstudianteService estudianteService,
                                CalificacionService calificacionService,
                                ReporteAcademicoService reporteAcademicoService) {
        this.estudianteService = estudianteService;
        this.calificacionService = calificacionService;
        this.reporteAcademicoService = reporteAcademicoService;
    }

    @GetMapping
    public String listarEstudiantes(Model model) {
        model.addAttribute("estudiantes", estudianteService.listarTodos());
        return "estudiantes/list";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("estudiante", new Estudiante());
        model.addAttribute("modoEdicion", false);
        return "estudiantes/form";
    }

    @PostMapping
    public String guardarEstudiante(@Valid @ModelAttribute("estudiante") Estudiante estudiante,
                                    BindingResult result,
                                    Model model) {
        if (result.hasErrors()) {
            model.addAttribute("modoEdicion", false);
            return "estudiantes/form";
        }

        estudianteService.guardar(estudiante);
        return "redirect:/estudiantes";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Estudiante estudiante = estudianteService.buscarPorId(id);
        model.addAttribute("estudiante", estudiante);
        model.addAttribute("modoEdicion", true);
        return "estudiantes/form";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizarEstudiante(@PathVariable Long id,
                                       @Valid @ModelAttribute("estudiante") Estudiante estudiante,
                                       BindingResult result,
                                       Model model) {
        if (result.hasErrors()) {
            model.addAttribute("modoEdicion", true);
            return "estudiantes/form";
        }

        estudianteService.actualizar(id, estudiante);
        return "redirect:/estudiantes";
    }

    @GetMapping("/{id}")
    public String verDetalleEstudiante(@PathVariable Long id, Model model) {
        Estudiante estudiante = estudianteService.buscarPorId(id);

        model.addAttribute("estudiante", estudiante);
        model.addAttribute("calificaciones", calificacionService.listarPorEstudiante(id));
        model.addAttribute("promedio", reporteAcademicoService.calcularPromedioEstudiante(id));

        return "estudiantes/detail";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarEstudiante(@PathVariable Long id) {
        estudianteService.eliminar(id);
        return "redirect:/estudiantes";
    }
}