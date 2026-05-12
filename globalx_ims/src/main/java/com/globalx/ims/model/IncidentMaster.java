// MODEL (incident_master)

package com.globalx.ims.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class IncidentMaster {

    private Integer incidentId;
    private String title;
    private String description;
    private LocalDateTime incidentDatetime;
    private LocalDateTime reportedDatetime;
    private String source;
    private String category;
    private Integer departmentId;
    private String location;
    private String severityInitial;
    private Integer reportedBy;
    private String status;

    private String departmentName;
    private String reportedByName;
    private Integer assignedTo;
    // getters setters


    public Integer getIncidentId() {
        return incidentId;
    }

    public void setIncidentId(Integer incidentId) {
        this.incidentId = incidentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getIncidentDatetime() {
        return incidentDatetime;
    }

    public void setIncidentDatetime(LocalDateTime incidentDatetime) {
        this.incidentDatetime = incidentDatetime;
    }

    public LocalDateTime getReportedDatetime() {
        return reportedDatetime;
    }

    public void setReportedDatetime(LocalDateTime reportedDatetime) {
        this.reportedDatetime = reportedDatetime;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getSeverityInitial() {
        return severityInitial;
    }

    public void setSeverityInitial(String severityInitial) {
        this.severityInitial = severityInitial;
    }

    public Integer getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(Integer reportedBy) {
        this.reportedBy = reportedBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
