package com.netflix.queryregistry.repository.postgres;

import com.netflix.queryregistry.mapper.RowMappers;
import com.netflix.queryregistry.model.Content;
import com.netflix.queryregistry.repository.ContentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile("postgres")
public class PostgresContentRepository implements ContentRepository {

    private final JdbcTemplate jdbc;

    public PostgresContentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Content> findById(Long id) {
        return jdbc.query(
            "SELECT * FROM content WHERE id = ?",
            RowMappers.CONTENT,
            id
        );
    }

    @Override
    public List<Content> findByGenre(String genre) {
        return jdbc.query(
            "SELECT * FROM content WHERE genre = ? ORDER BY release_date DESC",
            RowMappers.CONTENT,
            genre
        );
    }

    @Override
    public List<Content> topByWatchCount(int limit) {
        return jdbc.query(
            """
            SELECT c.*, COUNT(w.id) AS watch_count
            FROM content c
            JOIN watch_history w ON c.id = w.content_id
            GROUP BY c.id
            ORDER BY watch_count DESC
            LIMIT ?
            """,
            RowMappers.CONTENT,
            limit
        );
    }

    @Override
    public List<Content> newReleases(int limit) {
        return jdbc.query(
            """
            SELECT * FROM content
            WHERE release_date > NOW() - INTERVAL '30 days'
            ORDER BY release_date DESC
            LIMIT ?
            """,
            RowMappers.CONTENT,
            limit
        );
    }

    @Override
    public List<Content> watchedByUser(Long userId, int limit) {
        return jdbc.query(
            """
            SELECT c.*
            FROM content c
            JOIN watch_history w ON c.id = w.content_id
            WHERE w.user_id = ?
            ORDER BY w.watched_at DESC
            LIMIT ?
            """,
            RowMappers.CONTENT,
            userId,
            limit
        );
    }
}
