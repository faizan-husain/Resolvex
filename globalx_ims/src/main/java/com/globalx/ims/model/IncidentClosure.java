package com.globalx.ims.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class IncidentClosure {

    private Integer closureId;
    private Integer incidentId;
    private String closureSummary;
    private LocalDate closureDate;
    private Integer approvedBy;
    private String effectivenessReviewFlag;

}
