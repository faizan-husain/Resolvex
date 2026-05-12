package com.globalx.ims.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class IncidentListDTO {
    private int incidentId;
    private String title;
    private String category;
    private String departmentName;
    private String reportedByName;
    private String severityInitial;
    private String status;
    private LocalDateTime createdAt;
}
