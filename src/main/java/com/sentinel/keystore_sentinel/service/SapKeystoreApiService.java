package com.sentinel.keystore_sentinel.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.sentinel.keystore_sentinel.config.SapIntegrationProperties;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Objects;

@Service
public class SapKeystoreApiService {

    private final RestTemplate restTemplate;
    private final OAuthTokenService oAuthTokenService;
    private final SapIntegrationProperties properties;

    public SapKeystoreApiService(RestTemplate restTemplate,
            OAuthTokenService oAuthTokenService,
            SapIntegrationProperties properties) {
        this.restTemplate = restTemplate;
        this.oAuthTokenService = oAuthTokenService;
        this.properties = properties;
    }

    public JsonNode fetchAllKeystoreEntries() {
        String endpoint = properties.getOauth().getTenantUrl() + properties.getKeystore().getResourcePath();
        String accessToken = oAuthTokenService.getAccessToken();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<JsonNode> response = restTemplate.exchange(
                endpoint,
                HttpMethod.GET,
                request,
                JsonNode.class);

        return Objects.requireNonNull(response.getBody(), "SAP keystore API returned empty body");
    }
}