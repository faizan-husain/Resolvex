package com.globalx.ims.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class IncidentAuditLog {

    private Integer logId;
    private Integer incidentId;
    private String action;
    private Integer performedBy;
    private LocalDateTime performedAt;
    private String remarks;

    private String performedByName;
}
