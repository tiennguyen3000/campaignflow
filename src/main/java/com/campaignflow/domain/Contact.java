package com.campaignflow.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Một contact đến từ file của khách hàng.
 *
 * Chỉ lưu email_hash, không lưu email thô: PII tối thiểu ngay từ schema.
 * Chưa có outbox — cố ý, để mùa 3 dạy vì sao publish trong transaction là mất event.
 */
@Entity
@Table(name = "contacts")
public class Contact {

    @Id
    private UUID id;

    /** Mã contact bên hệ thống nguồn. Dùng để chống trùng khi file được import lại. */
    @Column(name = "external_ref", nullable = false, unique = true)
    private String externalRef;

    @Column(name = "email_hash", nullable = false)
    private String emailHash;

    @Column(nullable = false)
    private String status;

    @Column(name = "program_id", nullable = false)
    private String programId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Contact() {
    }

    public Contact(UUID id, String externalRef, String emailHash, String status,
                   String programId, Instant createdAt) {
        this.id = id;
        this.externalRef = externalRef;
        this.emailHash = emailHash;
        this.status = status;
        this.programId = programId;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getExternalRef() {
        return externalRef;
    }

    public String getEmailHash() {
        return emailHash;
    }

    public String getStatus() {
        return status;
    }

    public String getProgramId() {
        return programId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
