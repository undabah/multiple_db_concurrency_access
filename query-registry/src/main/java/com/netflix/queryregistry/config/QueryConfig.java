package com.netflix.queryregistry.config;

import com.netflix.queryregistry.mapper.RowMappers;
import com.netflix.queryregistry.registry.QueryRegistry;
import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import static com.netflix.queryregistry.registry.QueryRegistry.*;

@Component
public class QueryConfig {

    private final QueryRegistry registry;
    private final JdbcTemplate jdbc;

    public QueryConfig(QueryRegistry registry, JdbcTemplate jdbc) {
        this.registry = registry;
        this.jdbc = jdbc;
    }

    @PostConstruct
    public void registerQueries() {

        // -------------------------------------------------------
        // CONTENT QUERIES
        // -------------------------------------------------------

        registry.register("content.findById", params ->
            jdbc.query(
                "SELECT * FROM content WHERE id = ?",
                RowMappers.CONTENT,
                getLong(params, "id")
            )
        );

        registry.register("content.topByWatchCount", params ->
            jdbc.query(
                """
                SELECT c.*, COUNT(w.id) AS watch_count
                FROM content c
                JOIN watch_history w ON c.id = w.content_id
                GROUP BY c.id
                ORDER BY watch_count DESC
                LIMIT ?
                """,
                RowMappers.CONTENT,
                getIntOrDefault(params, "limit", 20)
            )
        );

        registry.register("content.newReleases", params ->
            jdbc.query(
                """
                SELECT * FROM content
                WHERE release_date > NOW() - INTERVAL '30 days'
                ORDER BY release_date DESC
                LIMIT ?
                """,
                RowMappers.CONTENT,
                getIntOrDefault(params, "limit", 20)
            )
        );

        registry.register("content.findByGenre", params ->
            jdbc.query(
                "SELECT * FROM content WHERE genre = ? ORDER BY release_date DESC",
                RowMappers.CONTENT,
                getString(params, "genre")
            )
        );

        // -------------------------------------------------------
        // USER QUERIES
        // -------------------------------------------------------

        registry.register("user.activeInLastNDays", params ->
            jdbc.query(
                """
                SELECT * FROM users
                WHERE last_login > NOW() - (? || ' days')::INTERVAL
                ORDER BY last_login DESC
                """,
                RowMappers.USER,
                getIntOrDefault(params, "days", 7)
            )
        );

        registry.register("user.watchedContent", params ->
            jdbc.query(
                """
                SELECT c.*
                FROM content c
                JOIN watch_history w ON c.id = w.content_id
                WHERE w.user_id = ?
                ORDER BY w.watched_at DESC
                LIMIT ?
                """,
                RowMappers.CONTENT,
                getLong(params, "userId"),
                getIntOrDefault(params, "limit", 50)
            )
        );

        registry.register("user.findByEmail", params ->
            jdbc.query(
                "SELECT * FROM users WHERE email = ?",
                RowMappers.USER,
                getString(params, "email")
            )
        );
    }
}
