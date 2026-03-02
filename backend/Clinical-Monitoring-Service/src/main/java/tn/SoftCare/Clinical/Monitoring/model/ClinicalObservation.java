package tn.SoftCare.Clinical.Monitoring.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

// NEW ENTITY - Was missing previously
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Data
@Document(collection = "clinical_observations")
public class ClinicalObservation {
    @Id
    private String id;                // observation_id [cite: 109]
    private String hospitalizationId; // [cite: 113]
    private String userId;            // Doctor or Nurse ID [cite: 114]

    private String observationText;   // [cite: 110]
    private String observationType;   // "DOCTOR_NOTE", "NURSE_NOTE" [cite: 112]
    private LocalDateTime observationDate; // [cite: 111]
}