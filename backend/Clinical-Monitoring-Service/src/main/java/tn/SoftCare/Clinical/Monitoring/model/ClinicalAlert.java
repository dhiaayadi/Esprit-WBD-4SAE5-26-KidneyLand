package tn.SoftCare.Clinical.Monitoring.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Data
@Document(collection = "clinical_alerts")
public class ClinicalAlert {
    @Id
    private String id;                // alert_id [cite: 117]
    private String hospitalizationId; // [cite: 123]
    private String vitalSignId;       // Link to the specific vital sign that triggered it [cite: 124]

    private String alertType;         // "HIGH_BP", "FEVER" [cite: 118]
    private String alertLevel;        // "WARNING", "CRITICAL" [cite: 119]
    private String message;           // [cite: 120]

    private LocalDateTime triggeredAt; // [cite: 121]
    private boolean isAcknowledged;    // [cite: 122]
}