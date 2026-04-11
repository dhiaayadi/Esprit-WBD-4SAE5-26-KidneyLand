package tn.SoftCare.Clinical.Monitoring.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data // @Data inclut déjà @Getter et @Setter, vous n'avez pas besoin de les remettre
@Document(collection = "clinical_alerts")
public class ClinicalAlert {
    @Id
    private String id;
    private String hospitalizationId;
    private String vitalSignId;

    // 🌟 LES NOUVEAUX CHAMPS POUR LE DOCTEUR
    private String patientId;
    private String department;
    private String roomNumber;

    private String alertType;
    private String alertLevel;
    private String message;

    private LocalDateTime triggeredAt;
    private boolean isAcknowledged;
}