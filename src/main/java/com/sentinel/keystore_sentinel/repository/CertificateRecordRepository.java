package com.sentinel.keystore_sentinel.repository;

import com.sentinel.keystore_sentinel.domain.CertificateRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CertificateRecordRepository extends JpaRepository<CertificateRecord, Long> {
    List<CertificateRecord> findAllByOrderByValidToAsc();
}