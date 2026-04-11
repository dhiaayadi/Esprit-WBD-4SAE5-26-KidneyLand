package tn.SoftCare.Clinical.Monitoring.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Document(collection = "vital_signs")
@AllArgsConstructor
@NoArgsConstructor
public class VitalSign {
    @Id
    private String id;                 // vital_sign_id
    private String hospitalizationId;  // REQUIRED: Link to the specific stay
    private String patientId;          // Useful for quick queries

    // The document specifies strict columns for these
    private double temperature;
    private double systolicPressure;   // e.g., 120
    private double diastolicPressure;  // e.g., 80
    private double heartRate;          // e.g., 75

    // 🌟 AJOUT DE L'ATTRIBUT MANQUANT
    private int oxygenLevel;           // e.g., 98 (SpO2 percentage)

    private LocalDateTime recordedAt;
}