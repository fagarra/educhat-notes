package com.tecnocomfenalco.educhatnotes.controller;

import com.tecnocomfenalco.educhatnotes.service.CalificacionService;
import com.tecnocomfenalco.educhatnotes.service.EstudianteService;
import com.tecnocomfenalco.educhatnotes.service.ReporteAcademicoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final EstudianteService estudianteService;
    private final CalificacionService calificacionService;
    private final ReporteAcademicoService reporteAcademicoService;

    public HomeController(EstudianteService estudianteService,
                          CalificacionService calificacionService,
                          ReporteAcademicoService reporteAcademicoService) {
        this.estudianteService = estudianteService;
        this.calificacionService = calificacionService;
        this.reporteAcademicoService = reporteAcademicoService;
    }

    @GetMapping("/")
    public String mostrarInicio(Model model) {
        model.addAttribute("totalEstudiantes", estudianteService.contarEstudiantes());
        model.addAttribute("totalCalificaciones", calificacionService.contarCalificaciones());
        model.addAttribute("estudiantesEnRiesgo", reporteAcademicoService.obtenerEstudiantesEnRiesgo().size());
        model.addAttribute("mejorPromedio", reporteAcademicoService.obtenerMejorPromedio());

        return "home/index";
    }
}