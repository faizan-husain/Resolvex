package com.globalx.ims.repository;

import com.globalx.ims.dto.IncidentListDTO;
import com.globalx.ims.model.IncidentMaster;
import com.globalx.ims.repository.rowmapper.IncidentListRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

@Repository
public class IncidentMasterRepository {

    // DEPENDENCY INJECTION (jdbcTemplate)
    private final JdbcTemplate jdbcTemplate;
    public IncidentMasterRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // insert incident in (DB)
    public int saveAndReturnId(IncidentMaster i) {

        String sql = """
                INSERT INTO incident_master
                (title, description, incident_datetime, reported_datetime,
                 source, category, department_id, location,
                 severity_initial, reported_by, status)
                VALUES (?,?,?,?,?,?,?,?,?,?,?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, i.getTitle());
            ps.setString(2, i.getDescription());
            ps.setObject(3, i.getIncidentDatetime());
            ps.setObject(4, i.getReportedDatetime());
            ps.setString(5, i.getSource());
            ps.setString(6, i.getCategory());
            ps.setInt(7, i.getDepartmentId());
            ps.setString(8, i.getLocation());
            ps.setString(9, i.getSeverityInitial());
            ps.setInt(10, i.getReportedBy());
            ps.setString(11, "REPORTED");
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue(); //  GENERATED ID
    }

    // get all incidents from (DB)
    public List<IncidentMaster> findAll(){
        String sql = "SELECT * FROM incident_master ORDER BY incident_id DESC";
        return jdbcTemplate.query(sql, new IncidentRowMapper());
    }

    // RowMapper DB row ko java object me covert krta
    static class IncidentRowMapper implements RowMapper<IncidentMaster> {

        @Override
        public IncidentMaster mapRow(ResultSet rs, int rowNum) throws SQLException {

            IncidentMaster i = new IncidentMaster();

            i.setIncidentId(rs.getInt("incident_id"));
            i.setTitle(rs.getString("title"));
            i.setDescription(rs.getString("description"));

            i.setIncidentDatetime(
                    rs.getTimestamp("incident_datetime").toLocalDateTime()
            );

            i.setReportedDatetime(
                    rs.getTimestamp("reported_datetime").toLocalDateTime()
            );

            i.setSource(rs.getString("source"));
            i.setCategory(rs.getString("category"));
            i.setDepartmentId(rs.getInt("department_id"));
            i.setLocation(rs.getString("location"));
            i.setSeverityInitial(rs.getString("severity_initial"));
            i.setReportedBy(rs.getInt("reported_by"));
            i.setStatus(rs.getString("status"));

            //  NEW FIELDS (IMPORTANT)
            i.setDepartmentName(rs.getString("department_name"));
            i.setReportedByName(rs.getString("reported_by_name"));

            return i;
        }
    }



    // incident STATUS update (DB)
    public int updateStatus(int incidentId, String status){
        String sql = "UPDATE incident_master SET status = ? WHERE incident_id = ?";
        int row = jdbcTemplate.update(sql, status, incidentId);

        return row;
    }

    // get a incident by id (DB)
    public IncidentMaster findById(int incidentId) {

        String sql = """
        SELECT 
            i.incident_id,
            i.title,
            i.description,
            i.incident_datetime,
            i.reported_datetime,
            i.source,
            i.category,
            i.department_id,
            i.location,
            i.severity_initial,
            i.reported_by,
            i.status,

            d.department_name AS department_name,
            u.name AS reported_by_name

        FROM incident_master i
        LEFT JOIN departments d ON i.department_id = d.department_id
        LEFT JOIN users u ON i.reported_by = u.user_id
        WHERE i.incident_id = ?
    """;

        return jdbcTemplate.queryForObject(sql, new IncidentRowMapper(), incidentId);
    }


    // get Status by Incident id (DB)
    public String getStatusByIncidentId(int incidentId) {
        String sql = "SELECT status FROM incident_master WHERE incident_id = ?";
        return jdbcTemplate.queryForObject(sql, String.class, incidentId);
    }


    // get List of Incident (DB)
    public List<IncidentListDTO> findAllForList() {

        String sql = """
        SELECT
            i.incident_id,
            i.title,
            i.category,
            d.department_name,
            u.name AS reported_by_name,
            i.severity_initial,
            i.status,
            i.created_at
        FROM incident_master i
        JOIN departments d ON i.department_id = d.department_id
        JOIN users u ON i.reported_by = u.user_id
        ORDER BY i.created_at DESC
    """;

        return jdbcTemplate.query(sql, new IncidentListRowMapper());
    }



}
