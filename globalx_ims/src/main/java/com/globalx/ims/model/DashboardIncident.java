package com.globalx.ims.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardIncident {

    private Integer incidentId;
    private String title;
    private String category;
    private String severityInitial;
    private String status;

    private String departmentName;
    private String reportedByName;

}
