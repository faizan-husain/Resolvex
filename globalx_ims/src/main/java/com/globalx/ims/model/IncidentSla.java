package com.globalx.ims.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class IncidentSla {

    private Integer slaId;
    private Integer incidentId;
    private LocalDate slaStart;
    private LocalDate slaEnd;
    private String breachedFlag;        // YES / NO
    private String escalationLevel;     // L1 L2 L3

}
