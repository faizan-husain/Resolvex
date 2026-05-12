package com.globalx.ims.service;

import com.globalx.ims.model.IncidentRiskAssessment;
import com.globalx.ims.repository.IncidentRiskAssessmentRepository;
import com.globalx.ims.repository.UserRepository;
import com.globalx.ims.util.EmailTemplateBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

@Service
public class IncidentRiskAssessmentService {

    private final IncidentRiskAssessmentRepository repo;
    private final IncidentMasterService incidentService;
    private final IncidentAuditLogService auditLogService;
    public IncidentRiskAssessmentService(IncidentRiskAssessmentRepository repo, IncidentMasterService incidentService, IncidentAuditLogService auditLogService) {
        this.repo = repo;
        this.incidentService = incidentService;
        this.auditLogService = auditLogService;
    }
    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepo;

    // INSERT Risk Assessment (BL)
    public void addRiskAssessment(int incidentId, IncidentRiskAssessment risk){

        //  ALWAYS SET FROM PATH
        risk.setIncidentId(incidentId);

        //  NULL SAFETY (frontend ke liye)
        if (risk.getRiskScore() != null && risk.getRiskScore() == 0) {
            risk.setRiskScore(null);
        }

        repo.save(risk);

        incidentService.updateIncidentStatus(
                incidentId,
                "ASSESSED",
                risk.getAssessedBy()
        );
        System.out.println("RISK = " + risk);


        // ASSESSED mail to ADMIN
        List<String> emails = userRepo.getAdminEmails();

        for (String email : new HashSet<>(emails)) {
            try {
                if (email != null && !email.isEmpty()) {

                    String html = EmailTemplateBuilder.buildTemplate(
                            "Risk Assessment Completed",
                            "Risk assessment has been completed for the incident.",
                            "ASSESSED",
                            incidentId
                    );

                    emailService.sendHtmlMail(
                            email,
                            "✅ Risk Assessment Completed - GlobalX IMS",
                            html
                    );
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    // GET Risk Assessment by incident id (BL)
    public IncidentRiskAssessment getRiskAssessment(int incidentId) {
        return repo.findByIncidentId(incidentId);
    }

}
