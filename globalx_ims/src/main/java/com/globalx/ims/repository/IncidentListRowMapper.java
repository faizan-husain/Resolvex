package com.globalx.ims.repository.rowmapper;

import com.globalx.ims.dto.IncidentListDTO;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class IncidentListRowMapper implements RowMapper<IncidentListDTO> {

    @Override
    public IncidentListDTO mapRow(ResultSet rs, int rowNum) throws SQLException {

        IncidentListDTO dto = new IncidentListDTO();
        dto.setIncidentId(rs.getInt("incident_id"));
        dto.setTitle(rs.getString("title"));
        dto.setCategory(rs.getString("category"));
        dto.setDepartmentName(rs.getString("department_name"));
        dto.setReportedByName(rs.getString("reported_by_name"));
        dto.setSeverityInitial(rs.getString("severity_initial"));
        dto.setStatus(rs.getString("status"));
        dto.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

        return dto;
    }
}
