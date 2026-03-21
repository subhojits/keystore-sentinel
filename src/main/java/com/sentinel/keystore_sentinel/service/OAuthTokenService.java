package com.sentinel.keystore_sentinel.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.sentinel.keystore_sentinel.config.SapIntegrationProperties;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

@Service
public class OAuthTokenService {

    private final RestTemplate restTemplate;
    private final SapIntegrationProperties properties;

    public OAuthTokenService(RestTemplate restTemplate, SapIntegrationProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    public String getAccessToken() {
        String raw = properties.getOauth().getClientId() + ":" + properties.getOauth().getClientSecret();
        String basicAuth = Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, "Basic " + basicAuth);
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(form, headers);

        ResponseEntity<JsonNode> response = restTemplate.postForEntity(
                properties.getOauth().getTokenUrl(),
                request,
                JsonNode.class);

        JsonNode body = Objects.requireNonNull(response.getBody(), "Token response body is empty");
        JsonNode accessToken = body.get("access_token");

        if (accessToken == null || accessToken.asText().isBlank()) {
            throw new IllegalStateException("OAuth token was not returned by SAP token service");
        }

        return accessToken.asText();
    }
}