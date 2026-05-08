package com.netflix.queryregistry.controller;

import com.netflix.queryregistry.model.QueryResult;
import com.netflix.queryregistry.registry.QueryNotFoundException;
import com.netflix.queryregistry.service.QueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/query")
public class QueryController {

    private final QueryService queryService;

    public QueryController(QueryService queryService) {
        this.queryService = queryService;
    }

    @PostMapping("/{key}")
    public ResponseEntity<QueryResult<?>> execute(
        @PathVariable String key,
        @RequestBody(required = false) Map<String, Object> params
    ) {
        QueryResult<?> result = queryService.execute(key, params != null ? params : Map.of());
        return ResponseEntity.ok(result);
    }

    @ExceptionHandler(QueryNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(QueryNotFoundException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadParam(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
