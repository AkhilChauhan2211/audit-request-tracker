package com.example.audit;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<AuditRequest, Long> {
    boolean existsByUrl(String url);
    Page<AuditRequest> findByStatus(Status status, Pageable pageable);
}
