package com.sentinel.keystore_sentinel.domain;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "certificate_record")
public class CertificateRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String alias;

    @Column(nullable = false, length = 40)
    private String type;

    @Column(nullable = false)
    private LocalDate validFrom;

    @Column(nullable = false)
    private LocalDate validTo;

    @Column(nullable = false)
    private Integer daysRemaining;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false, length = 80)
    private String ownerTeam;

    protected CertificateRecord() {
    }

    public CertificateRecord(String alias, String type, LocalDate validFrom, LocalDate validTo,
            Integer daysRemaining, String status, String ownerTeam) {
        this.alias = alias;
        this.type = type;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.daysRemaining = daysRemaining;
        this.status = status;
        this.ownerTeam = ownerTeam;
    }

    public Long getId() {
        return id;
    }

    public String getAlias() {
        return alias;
    }

    public String getType() {
        return type;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public Integer getDaysRemaining() {
        return daysRemaining;
    }

    public String getStatus() {
        return status;
    }

    public String getOwnerTeam() {
        return ownerTeam;
    }
}