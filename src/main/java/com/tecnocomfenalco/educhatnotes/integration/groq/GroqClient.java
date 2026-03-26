package com.tecnocomfenalco.educhatnotes.integration.groq;

import com.tecnocomfenalco.educhatnotes.config.GroqProperties;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class GroqClient {

    private final GroqProperties groqProperties;
    private final RestTemplate restTemplate;

    public GroqClient(GroqProperties groqProperties) {
        this.groqProperties = groqProperties;
        this.restTemplate = new RestTemplate();
    }

    public String generateResponse(String systemPrompt, String userPrompt) {
        if (groqProperties.getApiKey() == null || groqProperties.getApiKey().isBlank()) {
            throw new IllegalStateException("La API key de Groq no está configurada. Defina GROQ_API_KEY.");
        }

        String url = groqProperties.getBaseUrl() + groqProperties.getChatEndpoint();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(groqProperties.getApiKey());

        GroqRequest request = new GroqRequest(
                groqProperties.getModel(),
                List.of(
                        new GroqMessage("system", systemPrompt),
                        new GroqMessage("user", userPrompt)
                ),
                0.2
        );

        HttpEntity<GroqRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<GroqResponse> response = restTemplate.postForEntity(
                url,
                entity,
                GroqResponse.class
        );

        GroqResponse body = response.getBody();

        if (body == null || body.getChoices() == null || body.getChoices().isEmpty()) {
            throw new IllegalStateException("Groq respondió sin contenido utilizable.");
        }

        GroqResponse.Choice choice = body.getChoices().get(0);
        if (choice.getMessage() == null || choice.getMessage().getContent() == null) {
            throw new IllegalStateException("Groq respondió sin mensaje de contenido.");
        }

        return choice.getMessage().getContent().trim();
    }
}