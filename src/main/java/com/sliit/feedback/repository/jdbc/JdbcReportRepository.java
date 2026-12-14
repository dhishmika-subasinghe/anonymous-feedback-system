package com.sliit.feedback.repository.jdbc;

import com.sliit.feedback.domain.report.DeliveryStatus;
import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.report.ReportStatus;
import com.sliit.feedback.repository.ReportRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

/** JDBC storage for report workflow records. */
@Repository
public class JdbcReportRepository implements ReportRepository {
    private final JdbcTemplate jdbc;

    /** Uses Spring's configured database connection pool. */
    /** Creates the repository with its JDBC helper.
     * @param jdbc helper for database queries
     */
    public JdbcReportRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public Report save(Report report) {
        if (report.getId() == 0) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO reports(session_id,report_status,delivery_status,rejection_comment,delivery_attempts,file_path,created_at) VALUES (?,?,?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS);
                statement.setLong(1, report.getSessionId());
                statement.setString(2, report.getStatus().name());
                statement.setString(3, report.getDeliveryStatus().name());
                statement.setString(4, report.getRejectionComment());
                statement.setInt(5, report.getDeliveryAttempts());
                statement.setString(6, report.getFilePath());
                statement.setTimestamp(7, Timestamp.valueOf(report.getCreatedAt()));
                return statement;
            }, keys);
            report.setId(keys.getKey().longValue());
        } else {
            jdbc.update("UPDATE reports SET report_status=?,delivery_status=?,rejection_comment=?,delivery_attempts=?,file_path=? WHERE report_id=?",
                    report.getStatus().name(), report.getDeliveryStatus().name(), report.getRejectionComment(),
                    report.getDeliveryAttempts(), report.getFilePath(), report.getId());
        }
        return report;
    }

    @Override
    public Report findById(Long id) {
        List<Report> rows = jdbc.query("SELECT * FROM reports WHERE report_id=?", this::mapReport, id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public List<Report> findAll() {
        return jdbc.query("SELECT * FROM reports ORDER BY created_at DESC", this::mapReport);
    }

    @Override
    public List<Report> findByStatus(ReportStatus status) {
        return jdbc.query("SELECT * FROM reports WHERE report_status=? ORDER BY created_at",
                this::mapReport, status.name());
    }

    @Override
    public Report findBySessionId(long sessionId) {
        List<Report> rows = jdbc.query("SELECT * FROM reports WHERE session_id=? ORDER BY report_id DESC LIMIT 1",
                this::mapReport, sessionId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM reports WHERE report_id=?", id) > 0;
    }

    private Report mapReport(java.sql.ResultSet rs, int row) throws java.sql.SQLException {
        Report report = new Report(rs.getLong("report_id"), rs.getLong("session_id"),
                rs.getTimestamp("created_at").toLocalDateTime());
        report.setStatus(ReportStatus.valueOf(rs.getString("report_status")));
        report.setDeliveryStatus(DeliveryStatus.valueOf(rs.getString("delivery_status")));
        String filePath = rs.getString("file_path");
        if (filePath != null) report.setFilePath(filePath);
        report.setRejectionComment(rs.getString("rejection_comment"));
        report.setDeliveryAttempts(rs.getInt("delivery_attempts"));
        return report;
    }
}
