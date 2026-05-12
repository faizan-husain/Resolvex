package com.globalx.ims.controller;

import com.globalx.ims.model.DashboardIncident;
import com.globalx.ims.service.DashboardIncidentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard/incidents")
@CrossOrigin
public class DashboardIncidentController {

    private final DashboardIncidentService service;

    public DashboardIncidentController(DashboardIncidentService service) {
        this.service = service;
    }

    // REPORTER
    @GetMapping("/reporter/{userId}")
    public List<DashboardIncident> reporterIncidents(@PathVariable int userId){
        return service.reporterIncidents(userId);
    }

    // RISK MANAGER
    @GetMapping("/reported")
    public List<DashboardIncident> reportedIncidents(){
        return service.reportedIncidents();
    }

    // INVESTIGATOR
    @GetMapping("/assigned/{userId}")
    public List<DashboardIncident> assignedInvestigations(@PathVariable int userId){
        return service.assignedInvestigations(userId);
    }

    // COMPLIANCE
    @GetMapping("/investigated")
    public List<DashboardIncident> investigatedIncidents(){
        return service.investigatedIncidents();
    }

    // ADMIN TAB 1
    @GetMapping("/assessed")
    public List<DashboardIncident> assessedIncidents(){
        return service.assessedIncidents();
    }

    // ADMIN TAB 2
    @GetMapping("/closed")
    public List<DashboardIncident> closedIncidents(){
        return service.closedIncidents();
    }

}