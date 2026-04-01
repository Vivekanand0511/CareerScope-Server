package com.example.AI.Resume.Analyzer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();

    @SuppressWarnings("unchecked")
    public Map<String, Object> analyzeResume(String resumeText, String targetRole) throws Exception {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;
        
        // Slightly shortened prompt because the API will now enforce the JSON for us
        String prompt = "Analyze the following resume text against the target role of " + targetRole + ". " +
                "You must return the response STRICTLY as a raw JSON object. " +
                "Use EXACTLY these four keys: " +
                "1. \"match_score\": An integer from 0 to 100 representing how well the resume matches the target role. " +
                "2. \"suitedRole\": The single most suited specific job title for this candidate. " +
                "3. \"missing_skills\": A simple array of strings listing the top 5 missing skills. " +
                "4. \"roadmap\": A simple array of strings, where each string is one clear, readable paragraph explaining a step to improve. DO NOT use nested JSON objects or brackets inside this array. \n\n" +
                "Resume Text: " + resumeText;
                
        Map<String, Object> textPart = new HashMap<>();
        textPart.put("text", prompt);
        
        Map<String, Object> partMap = new HashMap<>();
        partMap.put("parts", Collections.singletonList(textPart));
        
        Map<String, Object> requestBodyMap = new HashMap<>();
        requestBodyMap.put("contents", Collections.singletonList(partMap));

        // *** THE MAGIC FIX: FORCE STRICT JSON MODE ***
        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("responseMimeType", "application/json");
        requestBodyMap.put("generationConfig", generationConfig);

        String requestBody = objectMapper.writeValueAsString(requestBodyMap);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        
        JsonNode rootNode = objectMapper.readTree(response.body());
        String extractedText = rootNode.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
        
        // We keep this as a safety net, but it likely won't even be needed anymore!
        extractedText = extractedText.replaceAll("(?s)^```json\\s*", "").replaceAll("(?s)\\s*```$", "").trim();
        
        return objectMapper.readValue(extractedText, Map.class);
    }
}