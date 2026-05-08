package org.example.multipledb.reporting;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class ReportRepository {

    private final JdbcTemplate jdbc;

    public ReportRepository(@Qualifier("reportingJdbcTemplate") JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Report> rowMapper = (rs, rn) -> {
        Report r = new Report();
        r.setId(rs.getLong("id"));
        r.setTitle(rs.getString("title"));
        r.setReportType(rs.getString("report_type"));
        r.setData(rs.getString("data"));
        r.setGeneratedAt(rs.getTimestamp("generated_at").toLocalDateTime());
        return r;
    };

    public List<Report> findAll() {
        return jdbc.query("SELECT * FROM reports ORDER BY id", rowMapper);
    }

    public Optional<Report> findById(Long id) {
        List<Report> result = jdbc.query("SELECT * FROM reports WHERE id = ?", rowMapper, id);
        return result.stream().findFirst();
    }

    public List<Report> findByType(String reportType) {
        return jdbc.query("SELECT * FROM reports WHERE report_type = ?", rowMapper, reportType);
    }

    public Report save(Report report) {
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO reports (title, report_type, data) VALUES (?, ?, ?::jsonb)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, report.getTitle());
            ps.setString(2, report.getReportType());
            ps.setString(3, report.getData());
            return ps;
        }, keyHolder);
        report.setId(((Number) keyHolder.getKeys().get("id")).longValue());
        return report;
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM reports WHERE id = ?", id);
    }
}
