package com.globalx.ims.reporting;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReportService {
    private final ReportRepository repo;
    public ReportService(ReportRepository repo) {
        this.repo = repo;
    }

    // 1.INCIDENT STATUS REPORT (BL)
    public List<Map<String, Object>> incidentsByStatus() {
        return repo.incidentByStatus();
    }

    // 2.INCIDENT BY DEPARTMENT (BL)
    public List<Map<String, Object>> incidentsByDepartment() {
        return repo.incidentByDepartment();
    }

    // 3.SLA BREACH REPORT (BL)
    public List<Map<String, Object>> slaBreaches() {
        return repo.slaBreaches();
    }

    // 4.PENDING CAPA REPORT (BL)
    public List<Map<String, Object>> pendingCapa() {
        return repo.pendingCapa();
    }

    // 5.CLOSED INCIDENTS REPORT (BL)
    public List<Map<String, Object>> closedIncidents() {
        return repo.closedIncidents();
    }

    // 6.FULL AUDIT REPORT (BL)
    public List<Map<String, Object>> auditReport(int incidentId) {
        return repo.fullAuditByIncident(incidentId);
    }

    //
    public List<Map<String, Object>> getFullAuditReport() {
        return repo.fullAuditReport();
    }
}
