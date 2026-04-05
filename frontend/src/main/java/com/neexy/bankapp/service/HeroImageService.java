package com.neexy.bankapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class HeroImageService {

    private static final String UNSPLASH_RANDOM_URL = "https://api.unsplash.com/photos/random?orientation=landscape&query=%s";
    private static final List<HeroImageData> LOGIN_FALLBACKS = List.of(
            new HeroImageData(
                    "https://images.unsplash.com/photo-1554224155-6726b3ff858f?auto=format&fit=crop&w=1400&q=80",
                    "Imagem de destaque para a area financeira.",
                    "Foto de Mikhail Nilov via Unsplash"
            ),
            new HeroImageData(
                    "https://images.unsplash.com/photo-1601597111158-2fceff292cdc?auto=format&fit=crop&w=1400&q=80",
                    "Tecnologia, seguranca e controle em um unico painel.",
                    "Foto de Towfiqu barbhuiya via Unsplash"
            )
    );
    private static final List<HeroImageData> REGISTER_FALLBACKS = List.of(
            new HeroImageData(
                    "https://images.unsplash.com/photo-1520607162513-77705c0f0d4a?auto=format&fit=crop&w=1400&q=80",
                    "Comece sua jornada com uma experiencia moderna e clara.",
                    "Foto de Alexander Mils via Unsplash"
            ),
            new HeroImageData(
                    "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=1400&q=80",
                    "Cadastro simples, fluxo visual forte e portfolio profissional.",
                    "Foto de Campaign Creators via Unsplash"
            )
    );

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String unsplashAccessKey;

    public HeroImageService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(6))
                .build();
        this.objectMapper = new ObjectMapper();
        this.unsplashAccessKey = readUnsplashAccessKey();
    }

    public HeroImageData getLoginImage() {
        return fetchImage("financial technology banking dashboard", LOGIN_FALLBACKS);
    }

    public HeroImageData getRegisterImage() {
        return fetchImage("mobile banking security technology", REGISTER_FALLBACKS);
    }

    private HeroImageData fetchImage(String query, List<HeroImageData> fallbacks) {
        if (unsplashAccessKey == null || unsplashAccessKey.isBlank()) {
            return randomFallback(fallbacks);
        }

        try {
            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(UNSPLASH_RANDOM_URL.formatted(encodedQuery)))
                    .timeout(Duration.ofSeconds(8))
                    .header("Accept-Version", "v1")
                    .header("Authorization", "Client-ID " + unsplashAccessKey)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return randomFallback(fallbacks);
            }

            JsonNode root = objectMapper.readTree(response.body());
            String imageUrl = root.path("urls").path("regular").asText(null);
            String photographerName = root.path("user").path("name").asText("Unsplash");

            if (imageUrl == null || imageUrl.isBlank()) {
                return randomFallback(fallbacks);
            }

            return new HeroImageData(
                    imageUrl,
                    "Imagem carregada dinamicamente para valorizar a experiencia do app.",
                    "Foto de " + photographerName + " via Unsplash"
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return randomFallback(fallbacks);
        } catch (IOException exception) {
            return randomFallback(fallbacks);
        }
    }

    private HeroImageData randomFallback(List<HeroImageData> fallbacks) {
        return fallbacks.get(ThreadLocalRandom.current().nextInt(fallbacks.size()));
    }

    private String readUnsplashAccessKey() {
        String env = System.getenv("UNSPLASH_ACCESS_KEY");
        if (env != null && !env.isBlank()) {
            return env;
        }
        String property = System.getProperty("unsplash.access.key");
        return property != null && !property.isBlank() ? property : null;
    }

    public record HeroImageData(
            String imageUrl,
            String supportingText,
            String attribution
    ) {
    }
}
