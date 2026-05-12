package com.globalx.ims.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class IncidentCapa {

    private Integer capaId;
    private Integer incidentId;
    private String actionType;
    private String actionDescription;
    private Integer ownerId;
    private LocalDate targetDate;
    private LocalDate actualDate;
    private String status;
}
