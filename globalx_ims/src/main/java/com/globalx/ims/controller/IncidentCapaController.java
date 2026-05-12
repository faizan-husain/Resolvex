package com.globalx.ims.controller;

import com.globalx.ims.model.IncidentCapa;
import com.globalx.ims.service.IncidentCapaService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/incidents")
@CrossOrigin
public class IncidentCapaController {

    private final IncidentCapaService service;
    public IncidentCapaController(IncidentCapaService service) {
        this.service = service;
    }

    // ADD CAPA API
    @PostMapping("/{id}/capa")
    public String addCapa(@PathVariable("id") int incidentId, @RequestParam int userId ,@RequestBody IncidentCapa capa){
        service.addCapa(incidentId,capa, userId);
        return "CAPA action added successfully";
    }

    // START CAPA API
    @PutMapping("/{id}/capa/{capaId}/start")
    public String startCapa(@PathVariable int capaId) {
        service.startCapa(capaId);
        return "CAPA started";
    }

    // COMPLETE CAPA API
    @PutMapping("/{id}/capa/{capaId}/complete")
    public String completeCapa(
            @PathVariable("id") int incidentId,
            @PathVariable int capaId,
            @RequestParam int userId) {

        service.completeCapa(incidentId, capaId, userId);
        return "CAPA completed and incident closed";
    }

    // GET CAPA BY INCIDENT_ID API
    @GetMapping("/{id}/capa")
    public IncidentCapa getCapaById(@PathVariable("id") int incidentId){
        return service.getCapaByIncidentId(incidentId);
    }
}
