package com.globalx.ims.controller;

import com.globalx.ims.model.IncidentSla;
import com.globalx.ims.service.IncidentSlaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class IncidentSlaController {

    private final IncidentSlaService service;
    public IncidentSlaController(IncidentSlaService service) {
        this.service = service;
    }

    // GET SLA BY INCIDENT ID API
    @GetMapping("/incidents/{id}/sla")
    public IncidentSla getSlaById(@PathVariable("id") int incidentId){
        return service.getSlaById(incidentId);
    }

    // GET ALL BREACHED FLAGS
    @GetMapping("/sla/breached")
    public List<IncidentSla> getBreachedSlas(){
        return service.getBreachedSlas();
    }
}
