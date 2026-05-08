package com.netflix.queryregistry.repository.postgres;

import com.netflix.queryregistry.mapper.RowMappers;
import com.netflix.queryregistry.model.User;
import com.netflix.queryregistry.repository.UserRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile("postgres")
public class PostgresUserRepository implements UserRepository {

    private final JdbcTemplate jdbc;

    public PostgresUserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<User> findByEmail(String email) {
        return jdbc.query(
            "SELECT * FROM users WHERE email = ?",
            RowMappers.USER,
            email
        );
    }

    @Override
    public List<User> activeInLastNDays(int days) {
        return jdbc.query(
            """
            SELECT * FROM users
            WHERE last_login > NOW() - (? || ' days')::INTERVAL
            ORDER BY last_login DESC
            """,
            RowMappers.USER,
            days
        );
    }
}
