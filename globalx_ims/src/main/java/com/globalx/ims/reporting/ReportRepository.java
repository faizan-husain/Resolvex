package com.globalx.ims.reporting;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class ReportRepository {

    private final JdbcTemplate jdbcTemplate;
    public ReportRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 1: INCIDENT STATUS REPORT (DB)
    public List<Map<String, Object>> incidentByStatus() {
        String sql = """
                    SELECT status, COUNT(*) AS total
                    FROM incident_master
                    GROUP BY status
                """;
        return jdbcTemplate.queryForList(sql);
    }

    // 2: INCIDENT BY DEPARTMENT (DB)
    public List<Map<String, Object>> incidentByDepartment() {

        String sql = """
        SELECT 
            d.department_name AS department,
            COUNT(i.incident_id) AS total
        FROM incident_master i
        LEFT JOIN departments d
            ON i.department_id = d.department_id
        GROUP BY d.department_name
        ORDER BY total DESC
    """;

        return jdbcTemplate.queryForList(sql);
    }

    // 3: SLA BREACH REPORT (DB)
    public List<Map<String, Object>> slaBreaches(){
        String sql = """
            SELECT *
            FROM incident_sla
            WHERE breached_flag = 'YES'
        """;
        return jdbcTemplate.queryForList(sql);
    }

    // 4: PENDING CAPA REPORT (DB)
    public List<Map<String, Object>> pendingCapa() {

        String sql = """
        SELECT
            c.capa_id,
            c.incident_id,
            c.action_type,
            c.action_description,
            u.name AS owner,
            c.target_date,
            c.status
        FROM incident_capa c
        LEFT JOIN users u
            ON c.owner_id = u.user_id
        WHERE c.status != 'COMPLETED'
        ORDER BY c.target_date ASC
    """;

        return jdbcTemplate.queryForList(sql);
    }

    // 5: CLOSED INCIDENTS REPORT (DB)
    public List<Map<String, Object>> closedIncidents() {

        String sql = """
        SELECT
            i.incident_id,
            i.title,
            d.department_name AS department,
            i.status,
            i.created_at AS reported_date
        FROM incident_master i
        LEFT JOIN departments d
            ON i.department_id = d.department_id
        WHERE i.status = 'CLOSED'
        ORDER BY i.created_at DESC
    """;

        return jdbcTemplate.queryForList(sql);
    }

    // 6: FULL AUDIT REPORT (DB)
    public List<Map<String, Object>> fullAuditByIncident(int incidentId) {

        String sql = """
        SELECT *
        FROM incident_audit_log
        WHERE incident_id = ?
        ORDER BY performed_at
    """;

        return jdbcTemplate.queryForList(sql, incidentId);
    }

    //
    public List<Map<String, Object>> fullAuditReport() {

        String sql = """
        SELECT
            l.log_id,
            l.incident_id,
            l.action,
            l.performed_at,
            COALESCE(u.name, 'SYSTEM') AS performed_by
        FROM incident_audit_log l
        LEFT JOIN users u
            ON l.performed_by = u.user_id
        ORDER BY l.performed_at DESC
    """;

        return jdbcTemplate.queryForList(sql);
    }


}
