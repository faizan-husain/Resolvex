package com.globalx.ims.reporting;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }


    // 1.INCIDENT STATUS REPORT API
    @GetMapping("/incidents-by-status")
    public List<Map<String, Object>> incidentsByStatus(){
        return service.incidentsByStatus();
    }

    // 2.INCIDENT BY DEPARTMENT API
    @GetMapping("/incidents-by-department")
    public List<Map<String, Object>> incidentsByDepartment() {
        return service.incidentsByDepartment();
    }

    // 3.SLA BREACH REPORT API
    @GetMapping("/sla-breaches")
    public List<Map<String, Object>> slaBreaches() {
        return service.slaBreaches();
    }

    // 4.PENDING CAPA REPORT API
    @GetMapping("/pending-capa")
    public List<Map<String, Object>> pendingCapa() {
        return service.pendingCapa();
    }

    // 5.CLOSED INCIDENTS REPORT API
    @GetMapping("/closed-incidents")
    public List<Map<String, Object>> closedIncidents() {
        return service.closedIncidents();
    }

    // 6.AUDIT BY ID API
    @GetMapping("/audit/{incidentId}")
    public List<Map<String, Object>> auditReport(@PathVariable int incidentId) {
        return service.auditReport(incidentId);
    }

    // 7. FULL AUDIT API
    @GetMapping("/audit")
    public List<Map<String, Object>> fullAuditReport() {
        return service.getFullAuditReport();
    }

    // PDF GENERAT API
    @GetMapping("/audit/pdf")
    public void exportAuditPdf(HttpServletResponse response) throws Exception {

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Globalx_Audit_Report.pdf"
        );

        List<Map<String, Object>> logs = service.getFullAuditReport();

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9);

        // Title
        Paragraph title = new Paragraph("Globalx IMS – Full Audit Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(15);
        document.add(title);

        // Table (5 columns)
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.2f, 1.2f, 3f, 2f, 2f});

        // Headers
        table.addCell(new PdfPCell(new Phrase("Log ID", headerFont)));
        table.addCell(new PdfPCell(new Phrase("Incident ID", headerFont)));
        table.addCell(new PdfPCell(new Phrase("Action", headerFont)));
        table.addCell(new PdfPCell(new Phrase("Performed By", headerFont)));
        table.addCell(new PdfPCell(new Phrase("Performed At", headerFont)));

        // Data rows
        for (Map<String, Object> log : logs) {
            table.addCell(new Phrase(String.valueOf(log.get("log_id")), bodyFont));
            table.addCell(new Phrase(String.valueOf(log.get("incident_id")), bodyFont));
            table.addCell(new Phrase(String.valueOf(log.get("action")), bodyFont));
            table.addCell(new Phrase(String.valueOf(log.get("performed_by")), bodyFont));
            table.addCell(new Phrase(String.valueOf(log.get("performed_at")), bodyFont));
        }

        document.add(table);
        document.close();
    }

}
