package tn.SoftCare.Hospitalization.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class ClinicalTimelineEventDTO {
    private LocalDateTime timestamp;
    private String type; // "ADMISSION", "REPORT", "TRANSFER", "DISCHARGE"
    private String title;
    private String description;
    private List<String> details; // Pour les traitements ou procédures
    private String doctorId;
}