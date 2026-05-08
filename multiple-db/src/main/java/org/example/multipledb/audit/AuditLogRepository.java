package org.example.multipledb.audit;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class AuditLogRepository {

    private final JdbcTemplate jdbc;

    public AuditLogRepository(@Qualifier("auditJdbcTemplate") JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<AuditLog> rowMapper = (rs, rn) -> {
        AuditLog a = new AuditLog();
        a.setId(rs.getLong("id"));
        a.setAction(rs.getString("action"));
        a.setTableName(rs.getString("table_name"));
        a.setRecordId(rs.getLong("record_id"));
        a.setPerformedBy(rs.getString("performed_by"));
        a.setPerformedAt(rs.getTimestamp("performed_at").toLocalDateTime());
        return a;
    };

    public List<AuditLog> findAll() {
        return jdbc.query("SELECT * FROM audit_logs ORDER BY performed_at DESC", rowMapper);
    }

    public List<AuditLog> findByTableName(String tableName) {
        return jdbc.query("SELECT * FROM audit_logs WHERE table_name = ?", rowMapper, tableName);
    }

    public AuditLog save(AuditLog log) {
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO audit_logs (action, table_name, record_id, performed_by) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, log.getAction());
            ps.setString(2, log.getTableName());
            ps.setLong(3, log.getRecordId());
            ps.setString(4, log.getPerformedBy());
            return ps;
        }, keyHolder);
        log.setId(((Number) keyHolder.getKeys().get("id")).longValue());
        return log;
    }
}
