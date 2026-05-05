package com.example.schedule.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class ExternalUserClient {
    private final OkHttpClient client;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    @Autowired
    public ExternalUserClient(@Value("${external.user-service.base-url:http://localhost:8081}") String baseUrl) {
        this(new OkHttpClient(), new ObjectMapper(), baseUrl);
    }

    ExternalUserClient(OkHttpClient client, ObjectMapper objectMapper, String baseUrl) {
        this.client = client;
        this.objectMapper = objectMapper;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public String fetchAccount(Long userId) throws IOException {
        Request request = new Request.Builder()
                .url(baseUrl + "/users/" + userId)
                .get()
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("failed to fetch external user");
            }
            JsonNode root = objectMapper.readTree(response.body().string());
            return root.path("account").asText();
        }
    }
}
