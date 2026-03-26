package com.tecnocomfenalco.educhatnotes.service;

import com.tecnocomfenalco.educhatnotes.dto.ChatResponseDto;
import com.tecnocomfenalco.educhatnotes.integration.groq.GroqClient;
import com.tecnocomfenalco.educhatnotes.util.IntentDetector;
import com.tecnocomfenalco.educhatnotes.util.PromptBuilder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ChatbotService {

    private final EstudianteService estudianteService;
    private final CalificacionService calificacionService;
    private final ReporteAcademicoService reporteAcademicoService;
    private final GroqClient groqClient;
    private final IntentDetector intentDetector;
    private final PromptBuilder promptBuilder;

    public ChatbotService(EstudianteService estudianteService,
                          CalificacionService calificacionService,
                          ReporteAcademicoService reporteAcademicoService,
                          GroqClient groqClient,
                          IntentDetector intentDetector,
                          PromptBuilder promptBuilder) {
        this.estudianteService = estudianteService;
        this.calificacionService = calificacionService;
        this.reporteAcademicoService = reporteAcademicoService;
        this.groqClient = groqClient;
        this.intentDetector = intentDetector;
        this.promptBuilder = promptBuilder;
    }

    public ChatResponseDto ask(String question) {
        IntentDetector.IntentType intent = intentDetector.detect(question);
        String context = buildContext(intent, question);

        String answer;
        try {
            answer = groqClient.generateResponse(
                    promptBuilder.buildSystemPrompt(),
                    promptBuilder.buildUserPrompt(question, context)
            );
        } catch (Exception ex) {
            answer = "No fue posible obtener respuesta de Groq en este momento. Contexto local: " + context;
        }

        return new ChatResponseDto(answer, intent.name(), true);
    }

    private String buildContext(IntentDetector.IntentType intent, String question) {
        return switch (intent) {
            case TOTAL_ESTUDIANTES ->
                    "Total de estudiantes registrados: " + estudianteService.contarEstudiantes();

            case TOTAL_CALIFICACIONES ->
                    "Total de calificaciones registradas: " + calificacionService.contarCalificaciones();

            case ESTUDIANTES_RIESGO -> buildRiskContext();

            case MEJOR_PROMEDIO -> buildBestAverageContext();

            case RESUMEN_GENERAL -> reporteAcademicoService.generarResumenGeneral();

            case PROMEDIO_ESTUDIANTE -> buildAverageByStudentContext(question);

            case DESCONOCIDA ->
                    "La pregunta no coincide con una intención conocida. Pide al usuario reformular con más precisión.";
        };
    }

    private String buildRiskContext() {
        List<ReporteAcademicoService.EstudianteResumen> risk = reporteAcademicoService.obtenerEstudiantesEnRiesgo();

        if (risk.isEmpty()) {
            return "No hay estudiantes en riesgo académico actualmente.";
        }

        StringBuilder sb = new StringBuilder("Estudiantes en riesgo académico:\n");
        for (ReporteAcademicoService.EstudianteResumen e : risk) {
            sb.append("- ")
                    .append(e.getNombreCompleto())
                    .append(" | curso: ")
                    .append(e.getCurso())
                    .append(" | promedio: ")
                    .append(e.getPromedio())
                    .append("\n");
        }
        return sb.toString();
    }

    private String buildBestAverageContext() {
        ReporteAcademicoService.EstudianteResumen best = reporteAcademicoService.obtenerMejorPromedio();

        if (best == null) {
            return "No hay datos suficientes para calcular el mejor promedio.";
        }

        return "Mejor promedio actual: " + best.getNombreCompleto()
                + ", curso " + best.getCurso()
                + ", promedio " + best.getPromedio();
    }

    private String buildAverageByStudentContext(String question) {
        String normalized = question.toLowerCase();
        String marker = "promedio de";
        int idx = normalized.indexOf(marker);

        if (idx < 0) {
            return "No se pudo extraer el nombre del estudiante.";
        }

        String candidateName = question.substring(idx + marker.length()).trim();
        if (candidateName.isBlank()) {
            return "No se indicó el nombre del estudiante.";
        }

        var matches = estudianteService.buscarPorTexto(candidateName);

        if (matches.isEmpty()) {
            return "No se encontró un estudiante que coincida con: " + candidateName;
        }

        if (matches.size() > 1) {
            StringBuilder sb = new StringBuilder("Se encontraron varios estudiantes que coinciden:\n");
            for (var e : matches) {
                sb.append("- ").append(e.getNombreCompleto())
                        .append(" | curso: ").append(e.getCurso())
                        .append("\n");
            }
            return sb.toString();
        }

        var student = matches.get(0);
        BigDecimal average = reporteAcademicoService.calcularPromedioEstudiante(student.getId());

        return "Estudiante encontrado: " + student.getNombreCompleto()
                + " | curso: " + student.getCurso()
                + " | promedio: " + average;
    }
}