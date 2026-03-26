package com.tecnocomfenalco.educhatnotes.util;

import org.springframework.stereotype.Component;

@Component
public class IntentDetector {

    public enum IntentType {
        TOTAL_ESTUDIANTES,
        TOTAL_CALIFICACIONES,
        PROMEDIO_ESTUDIANTE,
        ESTUDIANTES_RIESGO,
        MEJOR_PROMEDIO,
        RESUMEN_GENERAL,
        DESCONOCIDA
    }

    public IntentType detect(String question) {
        if (question == null || question.isBlank()) {
            return IntentType.DESCONOCIDA;
        }

        String q = question.toLowerCase().trim();

        if (q.contains("cuántos estudiantes") || q.contains("cuantos estudiantes") || q.contains("total de estudiantes")) {
            return IntentType.TOTAL_ESTUDIANTES;
        }

        if (q.contains("cuántas calificaciones") || q.contains("cuantas calificaciones") || q.contains("total de calificaciones")) {
            return IntentType.TOTAL_CALIFICACIONES;
        }

        if (q.contains("promedio de")) {
            return IntentType.PROMEDIO_ESTUDIANTE;
        }

        if (q.contains("riesgo")) {
            return IntentType.ESTUDIANTES_RIESGO;
        }

        if (q.contains("mejor promedio")) {
            return IntentType.MEJOR_PROMEDIO;
        }

        if (q.contains("resumen") || q.contains("rendimiento general") || q.contains("estado general")) {
            return IntentType.RESUMEN_GENERAL;
        }

        return IntentType.DESCONOCIDA;
    }
}