package com.globalx.ims.service;

import com.globalx.ims.repository.DashboardRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final DashboardRepository repo;

    public DashboardService(DashboardRepository repo){
        this.repo = repo;
    }

    public List<Map<String,Object>> statusSummary(){
        return repo.statusSummary();
    }

    public int totalIncidents(){
        return repo.totalIncidents();
    }

    public int closedIncidents(){
        return repo.closedIncidents();
    }

    public int investigatorTasks(int userId){
        return repo.investigatorTasks(userId);
    }

    public int capaPending(){
        return repo.capaPending();
    }

    public int reporterIncidents(int userId){
        return repo.reporterIncidents(userId);
    }

    public int riskPending() {
        return repo.riskPending();
    }

    public int adminActions() {
        return repo.adminActions();
    }
}
