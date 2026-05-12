package com.globalx.ims.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class DashboardRepository {

    private final JdbcTemplate jdbcTemplate;

    public DashboardRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // STATUS SUMMARY DB
    public List<Map<String,Object>> statusSummary(){

        String sql = """
        SELECT status, COUNT(*) AS count
        FROM incident_master
        GROUP BY status
    """;

        return jdbcTemplate.queryForList(sql);
    }

    // TOTAL INCIDENTS DB
    public int totalIncidents(){

        String sql = "SELECT COUNT(*) FROM incident_master";

        return jdbcTemplate.queryForObject(sql,Integer.class);
    }

    // CLOSED INCIDENTS
    public int closedIncidents(){

        String sql = """
        SELECT COUNT(*)
        FROM incident_master
        WHERE status = 'CLOSED'
    """;

        return jdbcTemplate.queryForObject(sql,Integer.class);
    }

    // MY REPORTED INCIDENT COUNT (DB)
    public int reporterIncidents(int userId){

        String sql = """
        SELECT COUNT(*)
        FROM incident_master
        WHERE reported_by = ?
    """;

        return jdbcTemplate.queryForObject(sql,Integer.class,userId);
    }

    // ALL REPORTED INCIDENT (DB)
    public int riskPending(){

        String sql = """
        SELECT COUNT(*)
        FROM incident_master
        WHERE status = 'REPORTED'
    """;

        return jdbcTemplate.queryForObject(sql,Integer.class);
    }

    // ALL ASSESSED INCIDENT (DB)
    public int adminActions(){

        String sql = """
        SELECT COUNT(*)
        FROM incident_master
        WHERE status = 'ASSESSED'
    """;

        return jdbcTemplate.queryForObject(sql,Integer.class);
    }




    // INVESTIGATOR DASHBOARD DB
    public int investigatorTasks(int userId){

        String sql = """
        SELECT COUNT(*)
        FROM incident_investigation inv
        JOIN incident_master i
        ON inv.incident_id = i.incident_id
        WHERE inv.assigned_to = ?
        AND i.status IN ('ASSIGNED','UNDER_INVESTIGATION')
    """;

        return jdbcTemplate.queryForObject(sql,Integer.class,userId);
    }

    // CAPA PENDING DB
    public int capaPending(){

        String sql = """
        SELECT COUNT(*)
        FROM incident_capa
        WHERE status != 'COMPLETED'
    """;

        return jdbcTemplate.queryForObject(sql,Integer.class);
    }

}
