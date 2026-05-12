package com.globalx.ims.controller;

import com.globalx.ims.model.IncidentAuditLog;
import com.globalx.ims.service.IncidentAuditLogService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/incidents")
@CrossOrigin
public class IncidentAuditLogController {

    private final IncidentAuditLogService service;
    public IncidentAuditLogController(IncidentAuditLogService service) {
        this.service = service;
    }

    // LOG READ API
    @GetMapping("/{id}/audit-log")
    public List<IncidentAuditLog> getAuditLog(@PathVariable("id") int incident_id){
        return service.getLogsByIncident(incident_id);
    }

}
