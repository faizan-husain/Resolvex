package com.globalx.ims.repository;

import com.globalx.ims.model.IncidentInvestigation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public class IncidentInvestigationRepository {

    private final JdbcTemplate jdbcTemplate;
    public IncidentInvestigationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ASSIGN INCIDENT (DB)
    public void assignIncident(int incidentId, int assignedTo){
        String sql = """ 
                INSERT INTO incident_investigation(incident_id,assigned_to,start_date,status)
                VALUES(?,?,?,?)
                """;

        jdbcTemplate.update(sql,incidentId,assignedTo, LocalDate.now(),"ASSIGNED");
    }

    // UPDATE INVESTIGATION DETAILS (DB)
    public void updateInvestigation(IncidentInvestigation inv){
        String sql = """
            UPDATE incident_investigation
            SET root_couse_category = ?,
                root_couse_description = ?,
                interim_controls = ?,
                status = ?
            WHERE incident_id = ?
        """;

        jdbcTemplate.update(sql,
                inv.getRootCouseCategory(),
                inv.getRootCouseDescription(),
                inv.getInterimControls(),
                "IN_PROGRESS",
                inv.getIncidentId());
    }

    // COMPLETE INVESTIGATION (DB)
    public void completeInvestigation(int incidentId){
        String sql = """
                UPDATE incident_investigation
                SET end_date = ?,status = ?
                WHERE incident_id = ?
                """;

        jdbcTemplate.update(sql,LocalDate.now(),"COMPLETED",incidentId);
    }

    // GET INVESTIGATION BY INCIDENT_ID (DB)
    public IncidentInvestigation findByIncidentId(int incidentId){
        String sql = "SELECT * FROM incident_investigation WHERE incident_id=?";
        return jdbcTemplate.queryForObject(sql, new InvestigationRowMapper(), incidentId);
    }

    //RowMapper
    static class InvestigationRowMapper implements RowMapper<IncidentInvestigation> {
        @Override
        public IncidentInvestigation mapRow(ResultSet rs, int rowNum) throws SQLException {
            IncidentInvestigation i = new IncidentInvestigation();
            i.setInvestigationId(rs.getInt("investigation_id"));
            i.setIncidentId(rs.getInt("incident_id"));
            i.setAssignedTo(rs.getInt("assigned_to"));
            i.setStartDate(rs.getDate("start_date").toLocalDate());
            if (rs.getDate("end_date") != null) {
                i.setEndDate(rs.getDate("end_date").toLocalDate());
            }
            i.setRootCouseCategory(rs.getString("root_couse_category"));
            i.setRootCouseDescription(rs.getString("root_couse_description"));
            i.setInterimControls(rs.getString("interim_controls"));
            i.setStatus(rs.getString("status"));
            return i;
        }
    }

    // INVESTIGATOR LIST API
    public List<Map<String, Object>> findInvestigators() {

        String sql = """
        SELECT u.user_id, u.name
        FROM users u
        JOIN roles r ON u.role_id = r.role_id
        WHERE r.role_name = 'INVESTIGATOR'
          AND u.status = 'ACTIVE'
        ORDER BY u.name
    """;

        return jdbcTemplate.queryForList(sql);
    }
}
