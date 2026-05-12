package com.globalx.ims.service;

import com.globalx.ims.model.IncidentClosure;
import com.globalx.ims.repository.IncidentClosureRepository;
import com.globalx.ims.repository.UserRepository;
import com.globalx.ims.util.EmailTemplateBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class IncidentClosureService {

    private final IncidentClosureRepository repo;
    private final IncidentMasterService incidentService;
    public IncidentClosureService(IncidentClosureRepository repo, IncidentMasterService incidentService) {
        this.repo = repo;

        this.incidentService = incidentService;
    }
    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepo;

    // ADD CLOSURE (BL)
    public void addClosure(int incidentId, IncidentClosure closure){

        closure.setIncidentId(incidentId);

        // if user did NOT send date, set today
        if (closure.getClosureDate() == null) {
            closure.setClosureDate(java.time.LocalDate.now());
        }

        repo.addClosure(closure);


        // CLOSED mail to REPORTER
        String email = userRepo.getReporterEmail(incidentId);

        try {
            if (email != null && !email.isEmpty()) {

                String html = EmailTemplateBuilder.buildTemplate(
                        "Incident Closed",
                        "Your reported incident has been successfully resolved.",
                        "CLOSED",
                        incidentId
                );

                emailService.sendHtmlMail(
                        email,
                        "✅ Incident Closed - GlobalX IMS",
                        html
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    // GET CLOSURE BY INCIDENT ID (BL)
    public IncidentClosure getClosureById(int incidentId){
        return repo.findByIncidentId(incidentId);
    }
}
