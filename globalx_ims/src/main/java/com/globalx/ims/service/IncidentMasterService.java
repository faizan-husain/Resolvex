package com.globalx.ims.service;

import com.globalx.ims.dto.IncidentListDTO;
import com.globalx.ims.model.IncidentMaster;
import com.globalx.ims.repository.IncidentMasterRepository;
import com.globalx.ims.repository.UserRepository;
import com.globalx.ims.util.EmailTemplateBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

@Service
public class IncidentMasterService {

    // DEPENDENCY INJECTION (repository)
    private final IncidentMasterRepository repo;
    private final IncidentAuditLogService auditLogService;
    private final IncidentSlaService incidentSlaService;

    public IncidentMasterService(IncidentMasterRepository repo, IncidentAuditLogService auditLogService, IncidentSlaService incidentSlaService) {
        this.repo = repo;
        this.auditLogService = auditLogService;
        this.incidentSlaService = incidentSlaService;

    }

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepo;


    // insert incident (BL)
    public void createIncident(IncidentMaster incident) {

        // SET TIME
        incident.setReportedDatetime(LocalDateTime.now());

        // STATUS
        incident.setStatus("REPORTED");

        // INSERT
        int generatedIncidentId = repo.saveAndReturnId(incident);

        incident.setIncidentId(generatedIncidentId);

        // SLA START
        incidentSlaService.startSla(generatedIncidentId);

        // AUDIT LOG
        auditLogService.logAction(
                generatedIncidentId,
                "INCIDENT CREATED",
                incident.getReportedBy()
        );

        // REPORT mail to RISK MANAGER
        List<String> emails = userRepo.getRiskManagerEmails();

        for (String email : new HashSet<>(emails)) {
            try {
                if (email != null && !email.isEmpty()) {

                    String html = EmailTemplateBuilder.buildTemplate(
                            "New Incident Reported",
                            "A new incident has been reported.<br><br><b>Title:</b> " + incident.getTitle(),
                            "REPORTED",
                            generatedIncidentId
                    );

                    emailService.sendHtmlMail(
                            email,
                            "🚨 New Incident Reported - GlobalX IMS",
                            html
                    );
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }




    // get all incidents (BL)
    public List<IncidentMaster> getAllIncidents() {
        return repo.findAll();
    }

    // incident STATUS update (BL)
    public void updateIncidentStatus(int incidentId, String newStatus, int userId){

        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("status can't be empty");
        }

        String currentStatus = repo.getStatusByIncidentId(incidentId);

        //  Status update only if different
        if (!newStatus.equals(currentStatus)) {

            repo.updateStatus(incidentId, newStatus);

            auditLogService.logAction(
                    incidentId,
                    "STATUS UPDATED TO " + newStatus,
                    userId
            );
        }

        //  SLA END MUST ALWAYS RUN WHEN STATUS = CLOSED
        if ("CLOSED".equals(newStatus)) {
            System.out.println("SLA END TRIGGERED FOR INCIDENT " + incidentId);
            incidentSlaService.endSla(incidentId);
        }
    }

    // get a incident by id (BL)
    public IncidentMaster getIncidentById(int incidentId){
        return repo.findById(incidentId);
    }

    // get all incident list (BL)
    public List<IncidentListDTO> getAllIncidentsForList() {
        return repo.findAllForList();
    }

}
