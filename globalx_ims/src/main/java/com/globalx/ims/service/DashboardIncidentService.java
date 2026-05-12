package com.globalx.ims.service;

import com.globalx.ims.model.DashboardIncident;
import com.globalx.ims.repository.DashboardIncidentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardIncidentService {

    private final DashboardIncidentRepository repo;

    public DashboardIncidentService(DashboardIncidentRepository repo) {
        this.repo = repo;
    }

    public List<DashboardIncident> reporterIncidents(int userId){
        return repo.reporterIncidents(userId);
    }

    public List<DashboardIncident> reportedIncidents(){
        return repo.reportedIncidents();
    }

    public List<DashboardIncident> assignedInvestigations(int userId){
        return repo.assignedInvestigations(userId);
    }

    public List<DashboardIncident> investigatedIncidents(){
        return repo.investigatedIncidents();
    }

    public List<DashboardIncident> assessedIncidents(){
        return repo.assessedIncidents();
    }

    public List<DashboardIncident> closedIncidents(){
        return repo.closedIncidents();
    }

}