package com.neexy.bankapp.http;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.neexy.bankapp.config.AppConfig;
import com.neexy.bankapp.model.ErrorResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public ApiClient() {
        this(AppConfig.DEFAULT_API_BASE_URL);
    }

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public <T> T get(String path, String token, TypeReference<T> typeReference) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(20))
                .GET()
                .header("Accept", "application/json");

        if (token != null && !token.isBlank()) {
            builder.header("Authorization", "Bearer " + token);
        }

        return send(builder.build(), typeReference);
    }

    public <T> T post(String path, Object body, String token, TypeReference<T> typeReference) {
        try {
            String payload = objectMapper.writeValueAsString(body);
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(20))
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json");

            if (token != null && !token.isBlank()) {
                builder.header("Authorization", "Bearer " + token);
            }

            return send(builder.build(), typeReference);
        } catch (IOException e) {
            throw new ApiException(500, "Nao foi possivel serializar a requisicao");
        }
    }

    private <T> T send(HttpRequest request, TypeReference<T> typeReference) {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return objectMapper.readValue(response.body(), typeReference);
            }

            throw new ApiException(response.statusCode(), extractErrorMessage(response.body(), response.statusCode()));
        } catch (IOException e) {
            throw new ApiException(500, "Falha na comunicacao com a API");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(500, "Requisicao interrompida");
        }
    }

    private String extractErrorMessage(String responseBody, int statusCode) {
        try {
            ErrorResponse errorResponse = objectMapper.readValue(responseBody, ErrorResponse.class);

            if (errorResponse.validationErrors() != null && !errorResponse.validationErrors().isEmpty()) {
                return errorResponse.validationErrors().values().iterator().next();
            }

            if (errorResponse.message() != null && !errorResponse.message().isBlank()) {
                return errorResponse.message();
            }
        } catch (Exception ignored) {
        }

        return "Erro na requisicao. Status: " + statusCode;
    }
}
