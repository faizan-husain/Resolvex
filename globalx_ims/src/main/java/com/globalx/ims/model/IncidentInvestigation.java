package com.globalx.ims.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class IncidentInvestigation {

    private Integer investigationId;
    private Integer incidentId;
    private Integer assignedTo;
    private LocalDate startDate;
    private LocalDate endDate;
    private String rootCouseCategory;
    private String rootCouseDescription;
    private String interimControls;
    private String status;

}
