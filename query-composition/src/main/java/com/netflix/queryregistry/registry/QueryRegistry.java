package com.netflix.queryregistry.registry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class QueryRegistry {

    private static final Logger log = LoggerFactory.getLogger(QueryRegistry.class);

    private final Map<String, QueryStrategy> registry = new ConcurrentHashMap<>();

    // Uygulama ayağa kalkarken tüm query'ler register edilir
    public void register(String key, QueryStrategy strategy) {
        if (registry.containsKey(key)) {
            throw new IllegalStateException("Query already registered: " + key);
        }
        registry.put(key, strategy);
        log.info("Query registered: {}", key);
    }

    public List<?> execute(String key, Map<String, Object> params) {
        log.debug("Executing query: {} with params: {}", key, params);

        return Optional.ofNullable(registry.get(key))
            .orElseThrow(() -> new QueryNotFoundException(key, registry.keySet()))
            .execute(params);
    }

    // Kayıtlı tüm key'leri döner — debug/monitoring için
    public Set<String> registeredKeys() {
        return Set.copyOf(registry.keySet());
    }

    // Parametre yardımcıları
    public static Long getLong(Map<String, Object> params, String key) {
        Object val = getRequired(params, key);
        return ((Number) val).longValue();
    }

    public static String getString(Map<String, Object> params, String key) {
        return (String) getRequired(params, key);
    }

    public static Integer getInt(Map<String, Object> params, String key) {
        Object val = getRequired(params, key);
        return ((Number) val).intValue();
    }

    public static Integer getIntOrDefault(Map<String, Object> params, String key, int defaultValue) {
        Object val = params.get(key);
        return val != null ? ((Number) val).intValue() : defaultValue;
    }

    private static Object getRequired(Map<String, Object> params, String key) {
        return Optional.ofNullable(params.get(key))
            .orElseThrow(() -> new IllegalArgumentException("Missing required parameter: " + key));
    }
}
