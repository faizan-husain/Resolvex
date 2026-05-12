package com.globalx.ims.repository;

import com.globalx.ims.model.DashboardIncident;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class DashboardIncidentRepository {

    private final JdbcTemplate jdbcTemplate;

    public DashboardIncidentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // REPORTER
    public List<DashboardIncident> reporterIncidents(int userId){

        String sql = """
        SELECT 
            i.incident_id,
            i.title,
            i.category,
            i.severity_initial,
            i.status,
            d.department_name,
            u.name AS reported_by_name
        FROM incident_master i
        LEFT JOIN departments d
            ON i.department_id = d.department_id
        LEFT JOIN users u
            ON i.reported_by = u.user_id
        WHERE i.reported_by = ?
        ORDER BY i.created_at DESC
        """;

        return jdbcTemplate.query(sql,new DashboardIncidentRowMapper(),userId);
    }


    // REPORTED
    public List<DashboardIncident> reportedIncidents(){

        String sql = """
        SELECT 
            i.incident_id,
            i.title,
            i.category,
            i.severity_initial,
            i.status,
            d.department_name,
            u.name AS reported_by_name
        FROM incident_master i
        LEFT JOIN departments d
            ON i.department_id = d.department_id
        LEFT JOIN users u
            ON i.reported_by = u.user_id
        WHERE i.status = 'REPORTED'
        ORDER BY i.created_at DESC
        """;

        return jdbcTemplate.query(sql,new DashboardIncidentRowMapper());
    }


    // INVESTIGATOR
    public List<DashboardIncident> assignedInvestigations(int userId){

        String sql = """
        SELECT
            i.incident_id,
            i.title,
            i.category,
            i.severity_initial,
            i.status,
            d.department_name,
            u.name AS reported_by_name
        FROM incident_master i
        JOIN incident_investigation inv
            ON i.incident_id = inv.incident_id
        LEFT JOIN departments d
            ON i.department_id = d.department_id
        LEFT JOIN users u
            ON i.reported_by = u.user_id
        WHERE inv.assigned_to = ?
        ORDER BY i.created_at DESC
        """;

        return jdbcTemplate.query(sql,new DashboardIncidentRowMapper(),userId);
    }


    // INVESTIGATED
    public List<DashboardIncident> investigatedIncidents(){

        String sql = """
        SELECT 
            i.incident_id,
            i.title,
            i.category,
            i.severity_initial,
            i.status,
            d.department_name,
            u.name AS reported_by_name
        FROM incident_master i
        LEFT JOIN departments d
            ON i.department_id = d.department_id
        LEFT JOIN users u
            ON i.reported_by = u.user_id
        WHERE i.status = 'INVESTIGATED'
        ORDER BY i.created_at DESC
        """;

        return jdbcTemplate.query(sql,new DashboardIncidentRowMapper());
    }


    // ASSESSED
    public List<DashboardIncident> assessedIncidents(){

        String sql = """
        SELECT 
            i.incident_id,
            i.title,
            i.category,
            i.severity_initial,
            i.status,
            d.department_name,
            u.name AS reported_by_name
        FROM incident_master i
        LEFT JOIN departments d
            ON i.department_id = d.department_id
        LEFT JOIN users u
            ON i.reported_by = u.user_id
        WHERE i.status = 'ASSESSED'
        ORDER BY i.created_at DESC
        """;

        return jdbcTemplate.query(sql,new DashboardIncidentRowMapper());
    }


    // CLOSED
    public List<DashboardIncident> closedIncidents(){

        String sql = """
        SELECT 
            i.incident_id,
            i.title,
            i.category,
            i.severity_initial,
            i.status,
            d.department_name,
            u.name AS reported_by_name
        FROM incident_master i
        LEFT JOIN departments d
            ON i.department_id = d.department_id
        LEFT JOIN users u
            ON i.reported_by = u.user_id
        WHERE i.status = 'CLOSED'
        ORDER BY i.created_at DESC
        """;

        return jdbcTemplate.query(sql,new DashboardIncidentRowMapper());
    }

    class DashboardIncidentRowMapper implements RowMapper<DashboardIncident>{

        @Override
        public DashboardIncident mapRow(ResultSet rs,int rowNum) throws SQLException {

            DashboardIncident i = new DashboardIncident();

            i.setIncidentId(rs.getInt("incident_id"));
            i.setTitle(rs.getString("title"));
            i.setCategory(rs.getString("category"));
            i.setSeverityInitial(rs.getString("severity_initial"));
            i.setStatus(rs.getString("status"));

            i.setDepartmentName(rs.getString("department_name"));
            i.setReportedByName(rs.getString("reported_by_name"));

            return i;
        }
    }

}