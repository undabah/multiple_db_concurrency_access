package com.netflix.queryregistry.model;

import java.util.List;

public record QueryResult<T>(
    String queryKey,
    List<T> data,
    int totalCount
) {
    public static <T> QueryResult<T> of(String key, List<T> data) {
        return new QueryResult<>(key, data, data.size());
    }
}
