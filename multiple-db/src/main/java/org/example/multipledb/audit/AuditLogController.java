package org.example.multipledb.audit;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogRepository repository;

    public AuditLogController(AuditLogRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<AuditLog> getAll() {
        return repository.findAll();
    }

    @GetMapping("/table/{tableName}")
    public List<AuditLog> getByTable(@PathVariable String tableName) {
        return repository.findByTableName(tableName);
    }

    @PostMapping
    public AuditLog create(@RequestBody AuditLog log) {
        return repository.save(log);
    }
}
