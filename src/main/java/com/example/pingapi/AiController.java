package com.example.pingapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@RestController
public class AiController {

    private static final String GEMINI_API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/";

    @Value("${GEMINI_API_KEY:}")
    private String apiKey;

    @Value("${GEMINI_MODEL:gemini-2.5-flash}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/ask")
    public ResponseEntity<String> ask(
            @RequestParam(value = "q", required = false) String prompt) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("GEMINI_API_KEY environment variable is not set.");
        }
        if (prompt == null || prompt.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Query parameter 'q' is required.");
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-goog-api-key", apiKey);

            ObjectNode requestBody = objectMapper.createObjectNode();
            ArrayNode contents = requestBody.putArray("contents");
            ObjectNode content = contents.addObject();
            ArrayNode parts = content.putArray("parts");
            parts.addObject().put("text", prompt);

            HttpEntity<String> request = new HttpEntity<String>(
                    objectMapper.writeValueAsString(requestBody), headers);
            String url = GEMINI_API_URL + model + ":generateContent";
            ResponseEntity<String> upstreamResponse = restTemplate.postForEntity(
                    url, request, String.class);

            JsonNode responseJson = objectMapper.readTree(upstreamResponse.getBody());
            JsonNode textNode = responseJson.path("candidates").path(0)
                    .path("content").path("parts").path(0).path("text");
            if (textNode.isMissingNode() || textNode.isNull()
                    || !textNode.isTextual() || textNode.asText().trim().isEmpty()) {
                return ResponseEntity.status(502).body("No response text returned by Gemini.");
            }
            return ResponseEntity.ok(textNode.asText());
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body("Gemini API error: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Request failed: " + e.getMessage());
        }
    }
}
