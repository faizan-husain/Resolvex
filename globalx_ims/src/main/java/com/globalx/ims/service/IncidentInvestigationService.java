package com.globalx.ims.service;

import com.globalx.ims.model.IncidentInvestigation;
import com.globalx.ims.repository.IncidentInvestigationRepository;
import com.globalx.ims.repository.UserRepository;
import com.globalx.ims.util.EmailTemplateBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

@Service
public class IncidentInvestigationService {

    private final IncidentInvestigationRepository repo;
    private final IncidentMasterService incidentService;
    private final IncidentAuditLogService auditLogService;
    public IncidentInvestigationService(IncidentInvestigationRepository repo, IncidentMasterService incidentService, IncidentAuditLogService auditLogService) {
        this.repo = repo;
        this.incidentService = incidentService;
        this.auditLogService = auditLogService;
    }
    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepo;

    // ASSIGN INCIDENT (BL)
    public void assignIncident(int incidentId, int assignedTo, int assignedBy){
        repo.assignIncident(incidentId,assignedTo);

        // update incident status
        incidentService.updateIncidentStatus(incidentId,"ASSIGNED",assignedBy);


        // ASSIGNED mail to assigned INVESTIGATOR
        String email = userRepo.getEmailById(assignedTo);

        try {
            if (email != null && !email.isEmpty()) {

                String html = EmailTemplateBuilder.buildTemplate(
                        "Investigation Assigned",
                        "You have been assigned a new investigation.",
                        "ASSIGNED",
                        incidentId
                );

                emailService.sendHtmlMail(
                        email,
                        "✅ Investigation Assigned - GlobalX IMS",
                        html
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    // UPDATE INVESTIGATION DETAILS (BL)
    public void updateInvestigation(int incidentId, IncidentInvestigation inv, int userId) {

        IncidentInvestigation existing = repo.findByIncidentId(incidentId);

        if(existing.getAssignedTo() != userId){
            throw new RuntimeException("You are not assigned to this investigation");
        }

        inv.setIncidentId(incidentId);
        repo.updateInvestigation(inv);

        incidentService.updateIncidentStatus(incidentId,"UNDER_INVESTIGATION",userId);
    }

    // COMPLETE INVESTIGATION (BL)
    public void completeInvestigation(int incidentId, int userId){
        repo.completeInvestigation(incidentId);

        // update status
        incidentService.updateIncidentStatus(incidentId,"INVESTIGATED",userId);


        // INVESTIGATED mail to COMPLIANCE
        List<String> emails = userRepo.getComplianceEmails();

        for (String email : new HashSet<>(emails)) {
            try {
                if (email != null && !email.isEmpty()) {

                    String html = EmailTemplateBuilder.buildTemplate(
                            "Investigation Completed",
                            "Investigation has been completed and is ready for compliance review.",
                            "INVESTIGATED",
                            incidentId
                    );

                    emailService.sendHtmlMail(
                            email,
                            "✅ Investigation Completed - GlobalX IMS",
                            html
                    );
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    // GET INVESTIGATION BY INCIDENT_ID (BL)
    public IncidentInvestigation getInvestigation(int incidentId){
        return repo.findByIncidentId(incidentId);
    }

    // GET INVESTIGATOR LIST
    public List<Map<String, Object>> getInvestigators() {
        return repo.findInvestigators();
    }
}
