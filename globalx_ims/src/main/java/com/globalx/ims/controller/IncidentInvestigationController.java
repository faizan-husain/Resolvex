package com.globalx.ims.controller;

import com.globalx.ims.model.IncidentInvestigation;
import com.globalx.ims.service.IncidentInvestigationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/incidents")
@CrossOrigin
public class IncidentInvestigationController {

    private final IncidentInvestigationService service;
    public IncidentInvestigationController(IncidentInvestigationService service) {
        this.service = service;
    }

    // ASSIGN INCIDENT API
    @PostMapping("/{id}/assign")
    public String assignIncident(@PathVariable("id")int incidentId, @RequestParam int assignedTo, @RequestParam int assignedBy ){
        service.assignIncident(incidentId,assignedTo,assignedBy);
        return "Incident assigned successfully";
    }

    // UPDATE INVESTIGATION API
    @PutMapping("/{id}/investigation")
    public String updateInvestigation(@PathVariable("id")int incidentId, @RequestParam int userId, @RequestBody IncidentInvestigation inv){
        service.updateInvestigation(incidentId,inv,userId);
        return "Investigation updated successfully";
    }

    // COMPLETE INVESTIGATION API
    @PutMapping("/{id}/investigation/complete")
    public String completeInvestigation(@PathVariable("id")int incidentId, @RequestParam int userId){
        service.completeInvestigation(incidentId,userId);
        return "Investigation completed successfully";
    }

    // GET INVESTIGATION BY INCIDENT_ID API
    @GetMapping("/{id}/investigation")
    public IncidentInvestigation getInvestigation(@PathVariable("id") int incidentId){
        return service.getInvestigation(incidentId);
    }

    // GET INVESTIGATOR LIST API
    @GetMapping("/investigators")
    public List<Map<String, Object>> getInvestigators() {
        return service.getInvestigators();
    }
}
