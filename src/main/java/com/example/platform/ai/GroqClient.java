package com.example.platform.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;

import java.util.Map;
import java.util.List;
import java.util.HashMap;

@Component
public class GroqClient {

    private final RestClient groqRestClient;
    private final RestClient hfRestClient;

    @Value("${ai.groq.model:llama-3.3-70b-versatile}")
    private String model;

    public GroqClient(@Value("${ai.groq.base-url:https://api.groq.com/openai/v1}") String groqUrl,
            @Value("${ai.groq.api-key}") String apiKey,
            @Value("${ai.huggingface.embedding-api:https://api-inference.huggingface.co/pipeline/feature-extraction/sentence-transformers/all-MiniLM-L6-v2}") String hfUrl) {

        this.groqRestClient = RestClient.builder()
                .baseUrl(groqUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();

        this.hfRestClient = RestClient.builder()
                .baseUrl(hfUrl)
                .build();
    }

    public String generate(String prompt) {
        return chat("You are a helpful assistant.", prompt);
    }

    public String chat(String systemMessage, String userMessage) {
        Map<String, Object> request = new HashMap<>();
        request.put("model", model);
        request.put("messages", List.of(
                Map.of("role", "system", "content", systemMessage),
                Map.of("role", "user", "content", userMessage)));
        request.put("stream", false);

        Map response = groqRestClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(Map.class);

        if (response != null && response.containsKey("choices")) {
            List choices = (List) response.get("choices");
            if (!choices.isEmpty()) {
                Map choice = (Map) choices.get(0);
                Map message = (Map) choice.get("message");
                return (String) message.get("content");
            }
        }
        return "Error: No response from Groq";
    }

    // For Embeddings using Hugging Face
    public List<Double> embed(String text) {
        Map<String, Object> request = new HashMap<>();
        request.put("inputs", text);

        // Hugging Face returns a List<Double> directly or a List<List<Double>>
        // depending on the input being a single string or a list.
        // For feature-extraction with a single string, it returns List<Double>.
        try {
            return hfRestClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(new org.springframework.core.ParameterizedTypeReference<List<Double>>() {
                    });
        } catch (Exception e) {
            System.err.println("Failed to get embeddings from Hugging Face: " + e.getMessage());
            // Return dummy embeddings to avoid breaking the application
            return new java.util.ArrayList<>(java.util.Collections.nCopies(384, 0.0));
        }
    }
}
