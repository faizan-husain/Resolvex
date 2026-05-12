package com.globalx.ims.service;

import com.globalx.ims.model.IncidentAuditLog;
import com.globalx.ims.repository.IncidentAuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IncidentAuditLogService {

    private final IncidentAuditLogRepository repo;
    public IncidentAuditLogService(IncidentAuditLogRepository repo) {
        this.repo = repo;
    }

    // insert log (BS)
    public void logAction(int incidentId, String action, int userId) {
        repo.insertLog(incidentId, action, userId);
    }

    // get log (BS)
    public List<IncidentAuditLog> getLogsByIncident(int incidentId) {
        return repo.findByIncidentId(incidentId);
    }
}
