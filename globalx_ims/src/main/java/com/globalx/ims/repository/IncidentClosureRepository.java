package com.globalx.ims.repository;

import com.globalx.ims.model.IncidentClosure;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class IncidentClosureRepository {

    private final JdbcTemplate jdbcTemplate;
    public IncidentClosureRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ADD CLOSURE (DB)
    public void addClosure(IncidentClosure c){
        String sql = """
                INSERT INTO incident_closure (incident_id,closure_summary,closure_date,approved_by,effectiveness_review_flag)
                VALUES(?,?,?,?,?)
                """;
        jdbcTemplate.update(sql,
                c.getIncidentId(),
                c.getClosureSummary(),
                c.getClosureDate(),
                c.getApprovedBy(),
                c.getEffectivenessReviewFlag()
                );
    }

    // GET CLOSURE BY INCIDENT ID (DB)
    public IncidentClosure findByIncidentId(int incidentId) {

        String sql = """
            SELECT *
            FROM incident_closure
            WHERE incident_id = ?
        """;

        return jdbcTemplate.queryForObject(sql,new IncidentClosureRowMapper(),incidentId);
    }

    //RowMapper
    static class IncidentClosureRowMapper implements RowMapper<IncidentClosure> {

        @Override
        public IncidentClosure mapRow(ResultSet rs, int rowNum) throws SQLException {

            IncidentClosure c = new IncidentClosure();
            c.setClosureId(rs.getInt("closure_id"));
            c.setIncidentId(rs.getInt("incident_id"));
            c.setClosureSummary(rs.getString("closure_summary"));
            c.setClosureDate(rs.getDate("closure_date").toLocalDate());
            c.setApprovedBy(rs.getInt("approved_by"));
            c.setEffectivenessReviewFlag(rs.getString("effectiveness_review_flag"));
            return c;
        }
    }
}
