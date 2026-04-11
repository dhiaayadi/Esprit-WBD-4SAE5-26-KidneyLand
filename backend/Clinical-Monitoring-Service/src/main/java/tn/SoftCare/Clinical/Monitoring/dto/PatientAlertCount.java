package tn.SoftCare.Clinical.Monitoring.dto;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
public class PatientAlertCount {
    // On dit explicitement : "Va chercher la valeur dans le champ _id de MongoDB"
    @Field("_id")
    private String id;

    private int totalAlerts;
}