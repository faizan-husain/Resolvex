package com.globalx.ims.controller;

import com.globalx.ims.dto.IncidentListDTO;
import com.globalx.ims.model.IncidentMaster;
import com.globalx.ims.service.IncidentMasterService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incidents")
@CrossOrigin
public class IncidentMasterController {

    // DEPENDENCY INJECTION (service)
    private final IncidentMasterService service;
    public IncidentMasterController(IncidentMasterService service) {
        this.service = service;
    }

    // INSERT INCIDENT API
    @PostMapping
    public String create(@RequestBody IncidentMaster incident){
        service.createIncident(incident);
        return "Incident created successfully";
    }

    // GET ALL INCIDENT API
    @GetMapping
    public List<IncidentListDTO> getAllIncidents() {
        return service.getAllIncidentsForList();
    }


    // GET A INCIDENT BY ID API
    @GetMapping("/{id}")
    public IncidentMaster getById(@PathVariable("id") int incidentId) {
        return service.getIncidentById(incidentId);
    }


    // UPDATE STATUS API
    @PutMapping("/{id}/status")
    public String updateStatus(@PathVariable("id") int incidentId, @RequestParam String status, @RequestParam int userId) {
        service.updateIncidentStatus(incidentId, status, userId);
        return "Incident status updated successfully";
    }





}
