package ru.starovoitov.docsservice.model.registry;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "approvals_registry", schema = "public", catalog = "registry_db")
public class ApprovalsRegistryEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id", nullable = false)
    private long id;
    @Basic
    @Column(name = "document_id", nullable = true)
    private Long documentId;
    @Basic
    @Column(name = "registered_at", nullable = true)
    private LocalDateTime registeredAt;
    @Basic
    @Column(name = "status", nullable = true, length = 10)
    private String status;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        ApprovalsRegistryEntity that = (ApprovalsRegistryEntity) object;
        return id == that.id && Objects.equals(documentId, that.documentId) && Objects.equals(registeredAt, that.registeredAt) && Objects.equals(status, that.status);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, documentId, registeredAt, status);
    }
}
