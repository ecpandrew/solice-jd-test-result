package com.example.report.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException.NotFound;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class StudentClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public StudentClient(
            RestTemplate restTemplate,
            ObjectMapper objectMapper,
            @Value("${node.api.base-url}") String baseUrl
    ) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public JsonNode fetchStudentById(String id, String authorization, String csrfToken, String cookie) {
        String url = baseUrl + "/api/v1/students/" + id;

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));

            if (authorization != null && !authorization.isBlank()) {
                headers.set("Authorization", authorization);
            }
            if (csrfToken != null && !csrfToken.isBlank()) {
                headers.set("x-csrf-token", csrfToken);
            }
            if (cookie != null && !cookie.isBlank()) {
                headers.set("Cookie", cookie);
            }

            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<String> res = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            JsonNode root = objectMapper.readTree(res.getBody());
            if (root.has("data") && root.get("data").isObject()) return root.get("data");
            return root;

        } catch (NotFound e) {
            throw new StudentNotFoundException("Student not found: " + id);
        } catch (Exception e) {
            throw new NodeApiException("Failed to fetch student from Node API: " + e.getMessage(), e);
        }
    }


    public static class StudentNotFoundException extends RuntimeException {
        public StudentNotFoundException(String msg) { super(msg); }
    }

    public static class NodeApiException extends RuntimeException {
        public NodeApiException(String msg, Throwable cause) { super(msg, cause); }
    }
}