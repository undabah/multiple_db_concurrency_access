package com.netflix.queryregistry.mapper;

import com.netflix.queryregistry.model.Content;
import com.netflix.queryregistry.model.User;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class RowMappers {

    public static final RowMapper<Content> CONTENT = (rs, rowNum) -> new Content(
        rs.getLong("id"),
        rs.getString("title"),
        rs.getString("genre"),
        rs.getTimestamp("release_date") != null
            ? rs.getTimestamp("release_date").toLocalDateTime()
            : null,
        hasColumn(rs, "watch_count") ? rs.getLong("watch_count") : null
    );

    public static final RowMapper<User> USER = (rs, rowNum) -> new User(
        rs.getLong("id"),
        rs.getString("username"),
        rs.getString("email"),
        rs.getTimestamp("last_login") != null
            ? rs.getTimestamp("last_login").toLocalDateTime()
            : null
    );

    private static boolean hasColumn(ResultSet rs, String columnName) {
        try {
            rs.findColumn(columnName);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
}
