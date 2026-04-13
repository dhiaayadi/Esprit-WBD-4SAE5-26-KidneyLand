package tn.SoftCare.Hospitalization.dto;

import lombok.Data;

@Data
public class HospitalizationResponse {
    private Long hospitalizationId;
    private String bedNumber;
    private String reason;
    private PatientDTO patient; // On inclut les détails du patient ici !
}