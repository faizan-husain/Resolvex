package com.globalx.ims.repository;

import com.globalx.ims.model.IncidentAuditLog;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class IncidentAuditLogRepository {

    private final JdbcTemplate jdbcTemplate;
    public IncidentAuditLogRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // INSERT AUDIT LOG (DB)
    public void insertLog(int incidentId, String action, int performedBy){
        String sql = "INSERT INTO incident_audit_log(incident_id, action, performed_by)VALUES (?, ?, ?)";
        jdbcTemplate.update(sql,incidentId,action,performedBy);
    }

    // GET AUDIT LOGS BY INCIDENT ID (DB)
    public List<IncidentAuditLog> findByIncidentId(int incidentId) {

        String sql = """
        SELECT
            l.log_id,
            l.incident_id,
            l.action,
            l.performed_by,
            l.performed_at,
            l.remarks,
            u.name AS performed_by_name
        FROM incident_audit_log l
        LEFT JOIN users u ON l.performed_by = u.user_id
        WHERE l.incident_id = ?
        ORDER BY l.performed_at DESC
    """;

        return jdbcTemplate.query(sql, new AuditLogRowMapper(), incidentId);
    }

    // RowMapper
    static class AuditLogRowMapper implements RowMapper<IncidentAuditLog> {

        @Override
        public IncidentAuditLog mapRow(ResultSet rs, int rowNum) throws SQLException {

            IncidentAuditLog log = new IncidentAuditLog();

            log.setLogId(rs.getInt("log_id"));
            log.setIncidentId(rs.getInt("incident_id"));
            log.setAction(rs.getString("action"));
            log.setPerformedBy(rs.getInt("performed_by"));
            log.setPerformedAt(rs.getTimestamp("performed_at").toLocalDateTime());
            log.setRemarks(rs.getString("remarks"));
            log.setPerformedByName(rs.getString("performed_by_name"));

            return log;
        }
    }
}
