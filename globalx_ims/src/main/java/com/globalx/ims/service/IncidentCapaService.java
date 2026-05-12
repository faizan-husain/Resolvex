package com.globalx.ims.service;

import com.globalx.ims.model.IncidentCapa;
import com.globalx.ims.repository.IncidentCapaRepository;
import com.globalx.ims.repository.UserRepository;
import com.globalx.ims.util.EmailTemplateBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

@Service
public class IncidentCapaService {

    private final IncidentCapaRepository repo;
    private final IncidentMasterService incidentService;
    public IncidentCapaService(IncidentCapaRepository repo, IncidentMasterService incidentService) {
        this.repo = repo;
        this.incidentService = incidentService;
    }
    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepo;

    // ADD CAPA (BL)
    public void addCapa(int incidentId, IncidentCapa capa, int userId){
        capa.setIncidentId(incidentId);
        repo.addCapa(capa);

        // status update (CAPA)
        incidentService.updateIncidentStatus(incidentId,"CAPA",userId);
    }

    // START CAPA (BL)
    public void startCapa(int capaId){
        repo.startCapa(capaId);
    }

    // COMPLETE CAPA (BL)
    public void completeCapa(int incidentId, int capaId, int userId) {

        repo.completeCapa(capaId); // status = COMPLETED, actual_date set

        // status update (CLOSED)
        incidentService.updateIncidentStatus(incidentId, "CLOSED",userId);


        // CAPA complete mail to ADMIN
        List<String> emails = userRepo.getAdminEmails();

        for (String email : new HashSet<>(emails)) {
            try {
                if (email != null && !email.isEmpty()) {

                    String html = EmailTemplateBuilder.buildTemplate(
                            "CAPA Submitted",
                            "Corrective and Preventive Action has been submitted.",
                            "CAPA",
                            incidentId
                    );

                    emailService.sendHtmlMail(
                            email,
                            "✅ CAPA Submitted - GlobalX IMS",
                            html
                    );
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    // GET CAPA BY INCIDENT_ID (BL)
    public IncidentCapa getCapaByIncidentId(int incidentId) {
        return repo.findByIncidentId(incidentId);
    }
}
