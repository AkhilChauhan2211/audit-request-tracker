package com.example.audit;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
    private static final Set<String> SORTABLE = Set.of("id", "url", "status", "createdAt", "updatedAt");
    private final AuditRepository repository;
    private final AuditStub stub;

    public AuditService(AuditRepository repository, AuditStub stub) {
        this.repository = repository;
        this.stub = stub;
    }

    public AuditRequest create(String rawUrl) {
        String url = stub.normalize(rawUrl);
        if (url.length() > 700) throw ApiException.badRequest("url", "URL must be 700 characters or fewer");
        if (repository.existsByUrl(url))
            throw new ApiException(HttpStatus.CONFLICT, "This URL has already been submitted", Map.of("url", "Duplicate URL"));
        return repository.save(new AuditRequest(url, stub.summarize(url)));
    }

    public Page<AuditRequest> list(Status status, int page, int size, String sort) {
        if (page < 0) throw ApiException.badRequest("page", "Must be 0 or more");
        if (size < 1 || size > 100) throw ApiException.badRequest("size", "Must be between 1 and 100");
        String[] p = sort.split(",", -1);
        if (p.length != 2 || !SORTABLE.contains(p[0]) || !(p[1].equals("asc") || p[1].equals("desc")))
            throw ApiException.badRequest("sort", "Use field,asc or field,desc");
        Sort order = Sort.by(Sort.Direction.fromString(p[1]), p[0]).and(Sort.by("id"));
        Pageable pageable = PageRequest.of(page, size, order);
        return status == null ? repository.findAll(pageable) : repository.findByStatus(status, pageable);
    }

    public List<AuditRequest> export(Status status) {
        Sort order = Sort.by(Sort.Direction.DESC, "createdAt");
        return status == null ? repository.findAll(order) : repository.findByStatus(status, order);
    }

    public AuditRequest get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Audit request not found", Map.of()));
    }

    @Transactional
    public AuditRequest changeStatus(Long id, Status next) {
        AuditRequest audit = get(id);
        if (!audit.getStatus().canMoveTo(next))
            throw new ApiException(HttpStatus.CONFLICT,
                    "Cannot change status from " + audit.getStatus() + " to " + next, Map.of("status", "Invalid transition"));
        audit.setStatus(next);
        return repository.saveAndFlush(audit);
    }
}
