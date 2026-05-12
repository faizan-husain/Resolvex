package com.globalx.ims.controller;

import com.globalx.ims.model.IncidentClosure;
import com.globalx.ims.service.IncidentClosureService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/incidents")
@CrossOrigin
public class IncidentClosureController {

    private final IncidentClosureService service;

    public IncidentClosureController(IncidentClosureService service) {
        this.service = service;
    }

    // ADD CLOSURE API
    @PostMapping("/{id}/closure")
    public String addClosure(@PathVariable("id") int incidentId, @RequestBody IncidentClosure closure){
        service.addClosure(incidentId, closure);
        return "Incident closure details saved successfully";
    }

    // GET CLOSURE BY INCIDENT ID API
    @GetMapping("/{id}/closure")
    public IncidentClosure getClosure(@PathVariable("id") int incidentId){
        return service.getClosureById(incidentId);
    }
}
