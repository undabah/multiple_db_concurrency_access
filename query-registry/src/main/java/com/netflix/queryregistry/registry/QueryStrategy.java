package com.netflix.queryregistry.registry;

import java.util.List;
import java.util.Map;

@FunctionalInterface
public interface QueryStrategy {
    List<?> execute(Map<String, Object> params);
}
