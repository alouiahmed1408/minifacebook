package com.example.MiniFaceBook.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Keeps the Render services awake: every 5 minutes it sends a small GET request
 * to the backend itself and to the front end.
 *
 * URLs come from environment variables (comma separated, no trailing slash needed):
 *   KEEP_ALIVE_URLS=https://minifacebook-api-89d4.onrender.com,https://your-frontend.onrender.com
 *
 * Any HTTP response (even 404) counts as traffic for Render, so the status is ignored.
 */
@Configuration
@EnableScheduling
public class KeepAlive {

    private final String[] urls;

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    public KeepAlive(@Value("${KEEP_ALIVE_URLS:https://minifacebook-api-89d4.onrender.com}") String[] urls) {
        this.urls = urls;
    }

    // 300000 ms = 5 minutes (Render free instances sleep after 15 minutes without traffic)
    @Scheduled(initialDelay = 300000, fixedRate = 300000)
    public void ping() {
        for (String url : urls) {
            if (url == null || url.isBlank()) {
                continue;
            }
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url.trim()))
                        .timeout(Duration.ofSeconds(60))
                        .GET()
                        .build();
                HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
                System.out.println("[KeepAlive] " + url + " -> " + response.statusCode());
            } catch (Exception e) {
                System.out.println("[KeepAlive] " + url + " failed: " + e.getMessage());
            }
        }
    }
}
