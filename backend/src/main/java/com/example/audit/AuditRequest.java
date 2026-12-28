package com.example.audit;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_request")
public class AuditRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 700)
    private String url;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;
    @Column(nullable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant updatedAt;
    @Column(nullable = false, length = 500)
    private String resultSummary;
    @Version
    private long version; // rejects two simultaneous status changes

    protected AuditRequest() {}
    public AuditRequest(String url, String resultSummary) { this.url = url; this.resultSummary = resultSummary; }

    @PrePersist void onCreate() { createdAt = updatedAt = Instant.now(); }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public String getUrl() { return url; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public String getResultSummary() { return resultSummary; }
}
