package com.globalx.ims.service;

import com.globalx.ims.model.IncidentSla;
import com.globalx.ims.repository.IncidentSlaRepository;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class IncidentSlaService {

    // Simple SLA rule: 2 days
    private static final int SLA_DAYS = 2;

    private final IncidentSlaRepository repo;
    public IncidentSlaService(IncidentSlaRepository repo) {
        this.repo = repo;
    }

    // START SLA (on incident creation) BL
    public void startSla(int incidentId){
        repo.startSla(incidentId);
    }

    // END SLA (on incident closure) BL
    public void endSla(int incidentId){

        IncidentSla sla = repo.findByIncidentId(incidentId);
        if(sla == null){
            return;
        }

        long daysTaken = ChronoUnit.DAYS.between(
                sla.getSlaStart(),
                java.time.LocalDate.now()
        );

        String breachedFlag = daysTaken > SLA_DAYS ? "YES" : "NO";
        String escalationLevel = breachedFlag.equals("YES") ? "L2" : "L1";

        repo.endSla(incidentId,breachedFlag,escalationLevel);
    }

    // GET SLA BY INCIDENT_ID BL
    public IncidentSla getSlaById(int incidentId){
        return repo.findByIncidentId(incidentId);
    }

    // GET ALL BREACHED SLA (MIS) BL
    public List<IncidentSla> getBreachedSlas(){
        return repo.findBreachedSlas();
    }


}
