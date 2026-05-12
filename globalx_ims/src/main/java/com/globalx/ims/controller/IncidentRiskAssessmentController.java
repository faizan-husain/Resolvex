package com.globalx.ims.controller;

import com.globalx.ims.model.IncidentRiskAssessment;
import com.globalx.ims.service.IncidentRiskAssessmentService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/incidents")
@CrossOrigin
public class IncidentRiskAssessmentController {

    private final IncidentRiskAssessmentService service;

    public IncidentRiskAssessmentController(IncidentRiskAssessmentService service) {
        this.service = service;
    }

    // ===============================
    // ADD RISK ASSESSMENT
    // ===============================
    @PostMapping("/{id}/risk")
    public String addRiskAssessment(
            @PathVariable("id") int incidentId,
            @RequestBody Map<String, Object> body
    ) {

        IncidentRiskAssessment risk = new IncidentRiskAssessment();

        //  SET FROM PATH
        risk.setIncidentId(incidentId);

        //  SAFE MANUAL MAPPING
        risk.setImpactLevel((String) body.get("impactLevel"));
        risk.setLikelihoodLevel((String) body.get("likelihoodLevel"));
        risk.setRiskRating((String) body.get("riskRating"));
        risk.setRegulatoryImpact((String) body.get("regulatoryImpact"));
        risk.setReputationalImpact((String) body.get("reputationalImpact"));

        // numbers (null safe)
        if (body.get("riskScore") != null) {
            risk.setRiskScore(((Number) body.get("riskScore")).intValue());
        }

        if (body.get("financialImpact") != null) {
            risk.setFinancialImpact(((Number) body.get("financialImpact")).doubleValue());
        }

        if (body.get("assessedBy") != null) {
            risk.setAssessedBy(((Number) body.get("assessedBy")).intValue());
        }

        // 🔥 SAVE
        service.addRiskAssessment(incidentId, risk);

        return "Risk assessment added successfully";
    }

// GET RISK ASSESSMENT BY INCIDENT_ID API
@GetMapping("/{id}/risk")
public IncidentRiskAssessment getRiskAssessment(@PathVariable("id") int incidentId)
{
    return service.getRiskAssessment(incidentId);
}
}