package com.example.audit;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audits")
public class AuditController {
    public record CreateBody(@NotBlank(message = "URL is required") String url) {}
    public record StatusBody(@NotNull(message = "Status is required") Status status) {}
    public record PageBody(List<AuditRequest> items, int page, int size, long totalItems, int totalPages) {}

    private final AuditService service;
    public AuditController(AuditService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuditRequest create(@Valid @RequestBody CreateBody body) { return service.create(body.url()); }

    @GetMapping
    public PageBody list(@RequestParam(required = false) Status status,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         @RequestParam(defaultValue = "createdAt,desc") String sort) {
        var r = service.list(status, page, size, sort);
        return new PageBody(r.getContent(), r.getNumber(), r.getSize(), r.getTotalElements(), r.getTotalPages());
    }

    @GetMapping(value = "/export", produces = "text/csv")
    public org.springframework.http.ResponseEntity<String> export(@RequestParam(required = false) Status status) {
        StringBuilder csv = new StringBuilder("id,url,status,createdAt,updatedAt,resultSummary\r\n");
        for (AuditRequest a : service.export(status)) {
            csv.append(a.getId()).append(',').append(quote(a.getUrl())).append(',').append(a.getStatus()).append(',')
               .append(a.getCreatedAt()).append(',').append(a.getUpdatedAt()).append(',')
               .append(quote(a.getResultSummary())).append("\r\n");
        }
        return org.springframework.http.ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"audits.csv\"")
                .body(csv.toString());
    }

    private static String quote(String value) { return "\"" + value.replace("\"", "\"\"") + "\""; }

    @GetMapping("/{id}")
    public AuditRequest get(@PathVariable Long id) { return service.get(id); }

    @PatchMapping("/{id}/status")
    public AuditRequest status(@PathVariable Long id, @Valid @RequestBody StatusBody body) {
        return service.changeStatus(id, body.status());
    }
}
