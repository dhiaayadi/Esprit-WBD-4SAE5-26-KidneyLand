package tn.SoftCare.Clinical.Monitoring.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Document(collection = "vital_signs")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class VitalSign {
    @Id
    private String id;                 // vital_sign_id [cite: 100]
    private String hospitalizationId;  // REQUIRED: Link to the specific stay [cite: 106]
    private String patientId;          // Useful for quick queries

    // The document specifies strict columns for these
    private double temperature;
    private double systolicPressure;   // e.g., 120
    private double diastolicPressure;  // e.g., 80
    private double heartRate;          // e.g., 75

    private LocalDateTime recordedAt;  // [cite: 105]
}