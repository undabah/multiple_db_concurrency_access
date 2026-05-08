package org.example.multipledb;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/snapshot")
public class MultiDbController {

    private final MultiDbQueryService service;

    public MultiDbController(MultiDbQueryService service) {
        this.service = service;
    }

    @GetMapping
    public MultiDbQueryService.MultiDbSnapshot snapshot() {
        return service.queryAll();
    }
}
