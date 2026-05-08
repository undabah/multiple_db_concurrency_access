package com.netflix.queryregistry.registry;

import java.util.Set;

public class QueryNotFoundException extends RuntimeException {

    public QueryNotFoundException(String key, Set<String> available) {
        super("Query not found: '%s'. Available queries: %s".formatted(key, available));
    }
}
