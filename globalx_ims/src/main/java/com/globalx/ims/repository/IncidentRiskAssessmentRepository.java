package com.globalx.ims.repository;

import com.globalx.ims.model.IncidentRiskAssessment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class IncidentRiskAssessmentRepository {

    private final JdbcTemplate jdbcTemplate;
    public IncidentRiskAssessmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // INSERT Risk Assessment (DB)
    public void save(IncidentRiskAssessment r){
        String sql = """
            INSERT INTO incident_risk_assessment
            (incident_id, impact_level, likelihood_level, risk_score,
             risk_rating, regulatory_impact, financial_impact,
             reputational_impact, assessed_by)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        jdbcTemplate.update(
                sql,
                r.getIncidentId(),
                r.getImpactLevel(),
                r.getLikelihoodLevel(),
                r.getRiskScore(),
                r.getRiskRating(),
                r.getRegulatoryImpact(),
                r.getFinancialImpact(),
                r.getReputationalImpact(),
                r.getAssessedBy()
        );
    }

    // GET Risk Assessment by incident id (DB)
    public IncidentRiskAssessment findByIncidentId(int incidentId){
        String sql = "SELECT * FROM incident_risk_assessment WHERE incident_id = ?";
        return jdbcTemplate.queryForObject(sql, new RiskAssessmentRowMapper(),incidentId);
    }

    // RowMapper
    static class RiskAssessmentRowMapper implements RowMapper<IncidentRiskAssessment>{

        @Override
        public IncidentRiskAssessment mapRow(ResultSet rs, int rowNum) throws SQLException {
            IncidentRiskAssessment r = new IncidentRiskAssessment();

            r.setAssessmentId(rs.getInt("assessment_id"));
            r.setIncidentId(rs.getInt("incident_id"));
            r.setImpactLevel(rs.getString("impact_level"));
            r.setLikelihoodLevel(rs.getString("likelihood_level"));
            r.setRiskScore(rs.getInt("risk_score"));
            r.setRiskRating(rs.getString("risk_rating"));
            r.setRegulatoryImpact(rs.getString("regulatory_impact"));
            r.setFinancialImpact(rs.getDouble("financial_impact"));
            r.setReputationalImpact(rs.getString("reputational_impact"));
            r.setAssessedBy(rs.getInt("assessed_by"));
            r.setAssessedAt(
                    rs.getTimestamp("assessed_at").toLocalDateTime()
            );
            return r;
        }
    }

}
