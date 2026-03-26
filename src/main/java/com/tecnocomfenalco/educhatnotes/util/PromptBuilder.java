package com.tecnocomfenalco.educhatnotes.util;

import org.springframework.stereotype.Component;

@Component
public class PromptBuilder {

    public String buildSystemPrompt() {
        return """
                Eres un asistente académico integrado en una aplicación web escolar.
                Responde en español.
                Sé claro, breve, profesional y preciso.
                No inventes datos que no estén en el contexto.
                Si el contexto es insuficiente, dilo explícitamente.
                """;
    }

    public String buildUserPrompt(String question, String context) {
        return """
                Pregunta del usuario:
                %s

                Contexto del sistema:
                %s

                Redacta una respuesta útil para el usuario final.
                """.formatted(question, context);
    }
}