package com.globalx.ims.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class IncidentRiskAssessment {

    private Integer assessmentId;
    private Integer incidentId;
    private String impactLevel;
    private String likelihoodLevel;
    private Integer riskScore;
    private String riskRating;
    private String regulatoryImpact;
    private Double financialImpact;
    private String reputationalImpact;
    private Integer assessedBy;
    private LocalDateTime assessedAt;
}