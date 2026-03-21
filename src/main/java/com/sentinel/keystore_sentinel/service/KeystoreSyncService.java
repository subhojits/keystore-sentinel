package com.sentinel.keystore_sentinel.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.sentinel.keystore_sentinel.config.SapIntegrationProperties;
import com.sentinel.keystore_sentinel.domain.CertificateRecord;
import com.sentinel.keystore_sentinel.repository.CertificateRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class KeystoreSyncService {

    private static final Pattern ODATA_DATE_PATTERN = Pattern.compile("/Date\\((\\d+)\\)/");

    private final SapKeystoreApiService sapKeystoreApiService;
    private final CertificateRecordRepository repository;
    private final SapIntegrationProperties properties;

    public KeystoreSyncService(SapKeystoreApiService sapKeystoreApiService,
            CertificateRecordRepository repository,
            SapIntegrationProperties properties) {
        this.sapKeystoreApiService = sapKeystoreApiService;
        this.repository = repository;
        this.properties = properties;
    }

    @Transactional
    public int syncFromSap() {
        if (!properties.isEnabled()) {
            throw new IllegalStateException("SAP integration is disabled. Check your local properties/profile.");
        }

        JsonNode root = sapKeystoreApiService.fetchAllKeystoreEntries();
        List<JsonNode> items = extractResults(root);

        List<CertificateRecord> records = items.stream()
                .map(this::mapNodeToRecord)
                .filter(Objects::nonNull)
                .toList();

        repository.deleteAllInBatch();
        repository.saveAll(records);

        return records.size();
    }

    private List<JsonNode> extractResults(JsonNode root) {
        List<JsonNode> results = new ArrayList<>();

        JsonNode dNode = root.path("d");
        JsonNode resultsNode = dNode.path("results");

        if (resultsNode.isArray()) {
            resultsNode.forEach(results::add);
            return results;
        }

        if (dNode.isArray()) {
            dNode.forEach(results::add);
            return results;
        }

        return results;
    }

    private CertificateRecord mapNodeToRecord(JsonNode node) {
        String alias = text(node, "Alias", "alias");
        String type = text(node, "Type", "type", "EntryType");
        LocalDate validFrom = parseDate(text(node, "ValidNotBefore", "validNotBefore"));
        LocalDate validTo = parseDate(text(node, "ValidNotAfter", "validNotAfter"));

        if (alias == null || validTo == null) {
            return null;
        }

        if (validFrom == null) {
            validFrom = LocalDate.now();
        }

        int daysRemaining = (int) ChronoUnit.DAYS.between(LocalDate.now(), validTo);
        String status = determineStatus(daysRemaining);

        return new CertificateRecord(
                alias,
                type != null ? type : "UNKNOWN",
                validFrom,
                validTo,
                daysRemaining,
                status,
                "Unassigned");
    }

    private String text(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.get(name);
            if (value != null && !value.isNull()) {
                String text = value.asText();
                if (!text.isBlank()) {
                    return text;
                }
            }
        }
        return null;
    }

    private LocalDate parseDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }

        Matcher matcher = ODATA_DATE_PATTERN.matcher(raw);
        if (matcher.matches()) {
            long epochMillis = Long.parseLong(matcher.group(1));
            return Instant.ofEpochMilli(epochMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
        }

        try {
            return OffsetDateTime.parse(raw).toLocalDate();
        } catch (Exception ignored) {
        }

        try {
            return LocalDateTime.parse(raw, DateTimeFormatter.ISO_DATE_TIME).toLocalDate();
        } catch (Exception ignored) {
        }

        try {
            return LocalDate.parse(raw);
        } catch (Exception ignored) {
        }

        return null;
    }

    private String determineStatus(int daysRemaining) {
        if (daysRemaining <= 7) {
            return "CRITICAL";
        }
        if (daysRemaining <= 30) {
            return "WARNING";
        }
        return "HEALTHY";
    }
}