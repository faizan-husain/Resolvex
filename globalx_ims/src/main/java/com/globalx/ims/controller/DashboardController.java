package com.globalx.ims.controller;

import com.globalx.ims.service.DashboardService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service){
        this.service = service;
    }

    // STATUS SUMMARY API
    @GetMapping("/status-summary")
    public List<Map<String,Object>> statusSummary(){
        return service.statusSummary();
    }

    // TOTAL INCIDENTS API
    @GetMapping("/total")
    public int totalIncidents(){
        return service.totalIncidents();
    }

    // CLOSED INCIDENTS API
    @GetMapping("/closed")
    public int closedIncidents(){
        return service.closedIncidents();
    }

    // MY REPORTED INCIDENT COUNT API (REPORTER)
    @GetMapping("/reporter/{userId}")
    public int reporterIncidents(@PathVariable int userId){
        return service.reporterIncidents(userId);
    }

    // ALL REPORTED INCIDENT API (RISK MANAGER)
    @GetMapping("/risk-pending")
    public int riskPending(){
        return service.riskPending();
    }

    // ALL ASSESSED INCIDENT API (ADMIN)
    @GetMapping("/admin-actions")
    public int adminActions(){
        return service.adminActions();
    }

    // INVESTIGATOR TASKS API (INVESTIGATOR)
    @GetMapping("/investigator/{userId}")
    public int investigatorTasks(@PathVariable int userId){
        return service.investigatorTasks(userId);
    }

    // CAPA PENDING API
    @GetMapping("/capa-pending")
    public int capaPending(){
        return service.capaPending();
    }
}