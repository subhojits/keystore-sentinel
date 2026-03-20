package com.sentinel.keystore_sentinel.config;

import com.sentinel.keystore_sentinel.domain.CertificateRecord;
import com.sentinel.keystore_sentinel.repository.CertificateRecordRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedSampleData(CertificateRecordRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }

            LocalDate today = LocalDate.now();

            repository.saveAll(List.of(
                    new CertificateRecord(
                            "sap-outbound-prod-cert",
                            "X509",
                            today.minusDays(320),
                            today.plusDays(5),
                            5,
                            "CRITICAL",
                            "Basis Team"),
                    new CertificateRecord(
                            "partner-sftp-signing",
                            "X509",
                            today.minusDays(280),
                            today.plusDays(18),
                            18,
                            "WARNING",
                            "B2B Support"),
                    new CertificateRecord(
                            "internal-api-trust",
                            "X509",
                            today.minusDays(140),
                            today.plusDays(76),
                            76,
                            "HEALTHY",
                            "Platform Ops"),
                    new CertificateRecord(
                            "cpi-client-keypair",
                            "KEY_PAIR",
                            today.minusDays(90),
                            today.plusDays(121),
                            121,
                            "HEALTHY",
                            "Integration Team")));
        };
    }
}