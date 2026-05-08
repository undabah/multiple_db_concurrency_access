package com.netflix.queryregistry.config;

import com.netflix.queryregistry.registry.QueryRegistry;
import com.netflix.queryregistry.repository.ContentRepository;
import com.netflix.queryregistry.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import static com.netflix.queryregistry.registry.QueryRegistry.*;

@Component
public class QueryConfig {

    private final QueryRegistry registry;
    private final ContentRepository contentRepository;
    private final UserRepository userRepository;

    public QueryConfig(
        QueryRegistry registry,
        ContentRepository contentRepository,
        UserRepository userRepository
    ) {
        this.registry = registry;
        this.contentRepository = contentRepository;
        this.userRepository = userRepository;
    }

    @PostConstruct
    public void registerQueries() {

        // -------------------------------------------------------
        // CONTENT QUERIES
        // -------------------------------------------------------

        registry.register("content.findById", params ->
            contentRepository.findById(getLong(params, "id"))
        );

        registry.register("content.topByWatchCount", params ->
            contentRepository.topByWatchCount(getIntOrDefault(params, "limit", 20))
        );

        registry.register("content.newReleases", params ->
            contentRepository.newReleases(getIntOrDefault(params, "limit", 20))
        );

        registry.register("content.findByGenre", params ->
            contentRepository.findByGenre(getString(params, "genre"))
        );

        // -------------------------------------------------------
        // USER QUERIES
        // -------------------------------------------------------

        registry.register("user.activeInLastNDays", params ->
            userRepository.activeInLastNDays(getIntOrDefault(params, "days", 7))
        );

        registry.register("user.watchedContent", params ->
            contentRepository.watchedByUser(
                getLong(params, "userId"),
                getIntOrDefault(params, "limit", 50)
            )
        );

        registry.register("user.findByEmail", params ->
            userRepository.findByEmail(getString(params, "email"))
        );
    }
}
