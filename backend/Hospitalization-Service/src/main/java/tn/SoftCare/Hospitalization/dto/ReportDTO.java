package tn.SoftCare.Hospitalization.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReportDTO {

    private String id;
    private LocalDateTime reportDate;
    private String diagnosis;
    private String notes;
    private String createdByUserId;

    private List<String> procedures;
    private List<String> treatmentsPerformed;
}