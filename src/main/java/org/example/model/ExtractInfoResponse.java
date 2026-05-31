package org.example.model;

import lombok.Data;
import org.example.model.enums.type;
import org.example.model.enums.status;
import java.time.LocalDate;

@Data
public class ExtractInfoResponse {

    private type applicationType;

    private LocalDate appliedDate;
    private LocalDate rfe;
    private LocalDate biometricsRequested;
    private LocalDate biometricsCompleted;
    private LocalDate applicationApproved;
    private LocalDate applicationReceived;

    private status applicationStatus;
}