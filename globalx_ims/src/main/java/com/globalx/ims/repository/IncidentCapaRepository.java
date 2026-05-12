package com.globalx.ims.repository;

import com.globalx.ims.model.IncidentCapa;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

@Repository
public class IncidentCapaRepository {

    private final JdbcTemplate jdbcTemplate;
    public IncidentCapaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ADD CAPA (DB)
    public void addCapa(IncidentCapa c){
        String sql = """
                INSERT INTO incident_capa (incident_id,action_type,action_description,owner_id,target_date,status)
                VALUES(?,?,?,?,?,?)
                """;
        jdbcTemplate.update(sql,
                c.getIncidentId(),
                c.getActionType(),
                c.getActionDescription(),
                c.getOwnerId(),
                c.getTargetDate(),
                "OPEN"
        );
    }

    // START CAPA (DB)
    public void startCapa(int capaId) {
        jdbcTemplate.update("UPDATE incident_capa SET status = ? WHERE capa_id = ?",
                "IN_PROGRESS", capaId);
    }

    // COMPLETE CAPA (DB)
    public void completeCapa(int capaId){
        jdbcTemplate.update(
                "UPDATE incident_capa SET status = ?, actual_date = ? WHERE capa_id = ?",
                "COMPLETED",
                LocalDate.now(),
                capaId
        );
    }

    // GET CAPA BY INCIDENT_ID
    public IncidentCapa findByIncidentId(int incidentId) {

        String sql = """
            SELECT *
            FROM incident_capa
            WHERE incident_id = ?
        """;

        return jdbcTemplate.queryForObject(
                sql,
                new IncidentCapaRowMapper(),
                incidentId
        );
    }

    // ROW MAPPER
    static class IncidentCapaRowMapper implements RowMapper<IncidentCapa> {

        @Override
        public IncidentCapa mapRow(ResultSet rs, int rowNum) throws SQLException {

            IncidentCapa c = new IncidentCapa();

            c.setCapaId(rs.getInt("capa_id"));
            c.setIncidentId(rs.getInt("incident_id"));
            c.setActionType(rs.getString("action_type"));
            c.setActionDescription(rs.getString("action_description"));
            c.setOwnerId(rs.getInt("owner_id"));

            if (rs.getDate("target_date") != null) {
                c.setTargetDate(rs.getDate("target_date").toLocalDate());
            }

            if (rs.getDate("actual_date") != null) {
                c.setActualDate(rs.getDate("actual_date").toLocalDate());
            }

            c.setStatus(rs.getString("status"));

            return c;
        }
    }
}
