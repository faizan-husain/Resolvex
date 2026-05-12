package com.globalx.ims.repository;

import com.globalx.ims.model.IncidentSla;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Repository
public class IncidentSlaRepository {

    private final JdbcTemplate jdbcTemplate;
    public IncidentSlaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // START SLA (on incident creation) DB
    public void startSla(int incidentId){
        String sql = """
                INSERT INTO incident_sla (incident_id,sla_start,breached_flag,escalation_level)
                VALUES (?,?,?,?)
                """;
        jdbcTemplate.update(sql,
                incidentId,
                LocalDate.now(),
                "NO",
                "L1"
                );
    }

    // END SLA (on incident closure) DB
    public void endSla(int incidentId, String breachedFlag, String escalationLevel){
        String sql = """
            UPDATE incident_sla
            SET sla_end = ?,breached_flag = ?,escalation_level = ?
            WHERE incident_id = ?
            """;

        jdbcTemplate.update(sql,
                LocalDate.now(),
                breachedFlag,
                escalationLevel,
                incidentId
        );
    }

    // GET SLA BY INCIDENT_ID DB
    public IncidentSla findByIncidentId(int incidentId) {

        String sql = """
            SELECT *
            FROM incident_sla
            WHERE incident_id = ?
        """;

        return jdbcTemplate.query(sql, new IncidentSlaRowMapper(),incidentId).stream().findFirst().orElse(null);
    }

    // GET ALL BREACHED SLA (MIS) DB
    public List<IncidentSla> findBreachedSlas(){
        String sql = """
                SELECT * FROM incident_sla
                WHERE breached_flag = 'YES'
                """;
        return jdbcTemplate.query(sql, new IncidentSlaRowMapper());
    }

    //RowMapper
    static class IncidentSlaRowMapper implements RowMapper<IncidentSla>{

        @Override
        public IncidentSla mapRow(ResultSet rs, int rowNum) throws SQLException {
            IncidentSla s = new IncidentSla();

            s.setSlaId(rs.getInt("sla_id"));
            s.setIncidentId(rs.getInt("incident_id"));
            s.setSlaStart(rs.getDate("sla_start").toLocalDate());
            if(rs.getDate("sla_end") != null){
                s.setSlaEnd(rs.getDate("sla_end").toLocalDate());
            }
            s.setBreachedFlag(rs.getString("breached_flag"));
            s.setEscalationLevel(rs.getString("escalation_level"));
            return s;
        }
    }
}
