package com.netflix.queryregistry.service;

import com.netflix.queryregistry.model.QueryResult;
import com.netflix.queryregistry.registry.QueryRegistry;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class QueryService {

    private final QueryRegistry registry;

    public QueryService(QueryRegistry registry) {
        this.registry = registry;
    }

    @SuppressWarnings("unchecked")
    public <T> QueryResult<T> execute(String key, Map<String, Object> params) {
        List<T> result = (List<T>) registry.execute(key, params);
        return QueryResult.of(key, result);
    }

    public QueryResult<?> execute(String key) {
        return execute(key, Map.of());
    }
}
